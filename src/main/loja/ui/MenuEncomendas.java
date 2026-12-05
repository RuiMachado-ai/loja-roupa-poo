package loja.ui;

import java.util.ArrayList;
import java.util.List;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;
import loja.produto.Produto;
import loja.stock.Local;
import loja.venda.Documento;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;
import loja.venda.Fatura;
import loja.venda.LinhaEncomenda;
import loja.venda.Talao;

/**
 * Menu de encomendas em modo texto: criar, pagar e acompanhar vendas.
 * <p>
 * Ao pagar, o stock sai do local escolhido, é emitido um documento
 * (<b>fatura</b> se a encomenda tiver cliente, <b>talão</b> se for
 * consumidor final) e o cliente ganha pontos de fidelização (1 ponto por
 * cada euro completo). Também mostra o histórico de compras de um cliente e
 * dá acesso ao menu de entregas. Os erros das regras de negócio são
 * mostrados ao utilizador e o menu continua.
 * </p>
 *
 * @author Rui Machado
 * @version 1.1
 * @since 2026
 * @see Encomenda
 * @see MenuEntregas
 */
public class MenuEncomendas {

    /** Quantidade máxima aceite por linha. */
    private static final int MAXIMO = 10_000;

    /** Pontos de fidelização ganhos por cada euro completo gasto. */
    private static final int PONTOS_POR_EURO = 1;

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Dados da loja. */
    private final DadosLoja dados;

    /**
     * Cria o menu de encomendas.
     *
     * @param consola consola de onde se leem as opções
     * @param dados   os dados da loja
     */
    public MenuEncomendas(Consola consola, DadosLoja dados) {
        this.consola = consola;
        this.dados = dados;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Encomendas");
            System.out.println("1. Nova encomenda");
            System.out.println("2. Listar encomendas");
            System.out.println("3. Ver detalhes");
            System.out.println("4. Adicionar produtos a uma encomenda");
            System.out.println("5. Pagar encomenda");
            System.out.println("6. Mudar estado");
            System.out.println("7. Histórico de compras de um cliente");
            System.out.println("8. Entregas");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 8);
            try {
                switch (opcao) {
                    case 1 -> novaEncomenda();
                    case 2 -> listar();
                    case 3 -> detalhes();
                    case 4 -> adicionarProdutos(pedirEncomenda());
                    case 5 -> pagar();
                    case 6 -> mudarEstado();
                    case 7 -> historico();
                    case 8 -> new MenuEntregas(consola, dados).executar();
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Cria uma encomenda (com cliente ou consumidor final) e pede os produtos.
     */
    private void novaEncomenda() {
        String nif = consola.lerTextoOpcional("NIF do cliente (vazio = consumidor final): ");
        Cliente cliente = null;
        if (!nif.isEmpty()) {
            cliente = dados.procurarCliente(nif);
            if (cliente == null) {
                throw new IllegalArgumentException("Cliente não encontrado: " + nif);
            }
        }
        Encomenda encomenda = new Encomenda(dados.proximoNumeroEncomenda(), cliente);
        dados.getEncomendas().add(encomenda);
        System.out.println("Encomenda #" + encomenda.getNumero() + " criada.");
        adicionarProdutos(encomenda);
    }

    /**
     * Pede produtos e quantidades até o utilizador deixar o código vazio.
     *
     * @param encomenda a encomenda a que se juntam os produtos
     */
    private void adicionarProdutos(Encomenda encomenda) {
        while (true) {
            String codigo = consola.lerTextoOpcional("Código do produto (vazio para terminar): ");
            if (codigo.isEmpty()) {
                return;
            }
            Produto produto = dados.procurarProduto(codigo);
            if (produto == null) {
                System.out.println("  ✗ Produto não encontrado: " + codigo);
                continue;
            }
            int quantidade = consola.lerInt("Quantidade: ", 1, MAXIMO);
            encomenda.adicionarLinha(produto, quantidade);
            System.out.println("  ✓ " + encomenda);
        }
    }

    /**
     * Lista todas as encomendas.
     */
    private void listar() {
        if (dados.getEncomendas().isEmpty()) {
            System.out.println("Ainda não há encomendas.");
            return;
        }
        for (Encomenda encomenda : dados.getEncomendas()) {
            System.out.println(encomenda);
        }
    }

    /**
     * Mostra as linhas de uma encomenda e o documento emitido, se existir.
     */
    private void detalhes() {
        Encomenda encomenda = pedirEncomenda();
        System.out.println(encomenda);
        for (LinhaEncomenda linha : encomenda.getLinhas()) {
            System.out.println("  " + linha);
        }
        for (Documento documento : dados.getDocumentos()) {
            if (documento.getEncomenda() == encomenda) {
                System.out.println(documento.gerarTexto());
            }
        }
    }

    /**
     * Mostra o histórico de compras de um cliente: as encomendas dele, o
     * número de compras pagas e o total gasto.
     */
    private void historico() {
        String nif = consola.lerTexto("NIF do cliente: ");
        Cliente cliente = dados.procurarCliente(nif);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não encontrado: " + nif);
        }
        System.out.println(cliente);
        int encontradas = 0;
        int pagas = 0;
        double total = 0;
        for (Encomenda encomenda : dados.getEncomendas()) {
            if (cliente.equals(encomenda.getCliente())) {
                encontradas++;
                System.out.println("  " + encomenda);
                if (encomenda.getEstado().estaPaga()) {
                    pagas++;
                    total += encomenda.getTotal();
                }
            }
        }
        if (encontradas == 0) {
            System.out.println("Ainda não tem compras.");
            return;
        }
        System.out.printf("Compras pagas: %d | Total gasto: %.2f€%n", pagas, total);
    }

    /**
     * Paga uma encomenda: verifica o stock, retira-o do local, muda o estado,
     * emite a fatura ou o talão e dá pontos de fidelidade ao cliente.
     */
    private void pagar() {
        Encomenda encomenda = pedirEncomenda();
        if (encomenda.getEstado() != EstadoEncomenda.CRIADA) {
            throw new IllegalStateException("A encomenda já está " + encomenda.getEstado() + ".");
        }
        if (encomenda.getLinhas().isEmpty()) {
            throw new IllegalStateException("A encomenda está vazia.");
        }
        List<Local> lojas = new ArrayList<>();
        for (Local local : dados.getLocais()) {
            if (local.vendeAoPublico()) {
                lojas.add(local);
            }
        }
        if (lojas.isEmpty()) {
            throw new IllegalStateException(
                    "Não há nenhuma loja para vender (registe uma no menu Stock).");
        }
        System.out.println("Locais de venda:");
        for (Local loja : lojas) {
            System.out.println("  " + loja);
        }
        String codigoLocal = consola.lerTexto("Código do local de onde sai o stock: ");
        Local local = dados.procurarLocal(codigoLocal);
        if (local == null || !local.vendeAoPublico()) {
            throw new IllegalArgumentException("Local de venda inválido: " + codigoLocal);
        }

        StringBuilder falta = new StringBuilder();
        for (LinhaEncomenda linha : encomenda.getLinhas()) {
            String codigo = linha.getProduto().getCodigo();
            if (!local.temStock(codigo, linha.getQuantidade())) {
                falta.append(String.format("%n  %s: tem %d, precisa de %d", codigo,
                        local.getQuantidade(codigo), linha.getQuantidade()));
            }
        }
        if (falta.length() > 0) {
            throw new IllegalStateException("Stock insuficiente em " + local.getNome() + ":" + falta);
        }

        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        for (LinhaEncomenda linha : encomenda.getLinhas()) {
            local.removerStock(linha.getProduto().getCodigo(), linha.getQuantidade());
        }

        Documento documento;
        if (encomenda.getCliente() == null) {
            documento = new Talao(dados.proximoNumeroDocumento("TL"), encomenda);
        } else {
            documento = new Fatura(dados.proximoNumeroDocumento("FT"), encomenda);
        }
        dados.getDocumentos().add(documento);
        System.out.println("Encomenda paga.");
        documento.imprimir();
        atribuirPontos(encomenda);
    }

    /**
     * Dá pontos de fidelidade ao cliente da encomenda paga (1 ponto por cada
     * euro completo). Consumidores finais não têm pontos.
     *
     * @param encomenda a encomenda acabada de pagar
     */
    private void atribuirPontos(Encomenda encomenda) {
        Cliente cliente = encomenda.getCliente();
        if (cliente == null) {
            return;
        }
        int pontos = (int) Math.floor(encomenda.getTotal()) * PONTOS_POR_EURO;
        if (pontos > 0) {
            cliente.adicionarPontos(pontos);
            System.out.printf("%s ganhou %d pontos (total %d, nível %s).%n", cliente.getNome(),
                    pontos, cliente.getPontos(), cliente.getNivel());
        }
    }

    /**
     * Faz avançar a encomenda no seu ciclo de vida. O pagamento tem opção
     * própria e só se cancelam encomendas ainda não pagas (para não perder
     * o stock).
     */
    private void mudarEstado() {
        Encomenda encomenda = pedirEncomenda();
        List<EstadoEncomenda> possiveis = new ArrayList<>();
        for (EstadoEncomenda estado : EstadoEncomenda.values()) {
            if (!encomenda.getEstado().podeMudarPara(estado) || estado == EstadoEncomenda.PAGA) {
                continue;
            }
            if (estado == EstadoEncomenda.CANCELADA && encomenda.getEstado() != EstadoEncomenda.CRIADA) {
                continue;
            }
            possiveis.add(estado);
        }
        if (possiveis.isEmpty()) {
            System.out.println("Esta encomenda está " + encomenda.getEstado()
                    + " e não tem mudanças disponíveis aqui (o pagamento é a opção 5).");
            return;
        }
        for (int i = 0; i < possiveis.size(); i++) {
            System.out.println((i + 1) + ". " + possiveis.get(i));
        }
        int escolha = consola.lerInt("Novo estado: ", 1, possiveis.size());
        encomenda.mudarEstado(possiveis.get(escolha - 1));
        System.out.println("Estado atualizado: " + encomenda);
    }

    /**
     * Pede o número de uma encomenda.
     *
     * @return a encomenda escolhida
     * @throws IllegalArgumentException se não existir
     */
    private Encomenda pedirEncomenda() {
        int numero = consola.lerInt("Número da encomenda: ", 1, Integer.MAX_VALUE);
        Encomenda encomenda = dados.procurarEncomenda(numero);
        if (encomenda == null) {
            throw new IllegalArgumentException("Encomenda não encontrada: #" + numero);
        }
        return encomenda;
    }
}
