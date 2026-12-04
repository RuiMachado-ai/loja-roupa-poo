package loja.ui;

import loja.persistencia.DadosLoja;
import loja.produto.Produto;
import loja.stock.Armazem;
import loja.stock.Local;
import loja.stock.LojaFisica;
import loja.stock.LojaOnline;

/**
 * Menu de stock em modo texto: locais, entradas, saídas, transferências e rutura.
 * <p>
 * Os erros das regras de negócio (ex: stock insuficiente, armazém cheio)
 * são mostrados ao utilizador e o menu continua.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Local
 */
public class MenuStock {

    /** Quantidade máxima aceite numa operação. */
    private static final int MAXIMO = 1_000_000;

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Dados da loja. */
    private final DadosLoja dados;

    /**
     * Cria o menu de stock.
     *
     * @param consola consola de onde se leem as opções
     * @param dados   os dados da loja
     */
    public MenuStock(Consola consola, DadosLoja dados) {
        this.consola = consola;
        this.dados = dados;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Stock");
            System.out.println("1. Novo local");
            System.out.println("2. Listar locais");
            System.out.println("3. Entrada de stock");
            System.out.println("4. Saída de stock");
            System.out.println("5. Consultar stock de um produto");
            System.out.println("6. Produtos em rutura");
            System.out.println("7. Transferir entre locais");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 7);
            try {
                switch (opcao) {
                    case 1 -> novoLocal();
                    case 2 -> listarLocais();
                    case 3 -> entrada();
                    case 4 -> saida();
                    case 5 -> consultar();
                    case 6 -> rutura();
                    case 7 -> transferir();
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Regista um armazém, uma loja física ou uma loja online.
     */
    private void novoLocal() {
        int tipo = consola.lerInt("Tipo (1-Armazém, 2-Loja física, 3-Loja online): ", 1, 3);
        String codigo = consola.lerTexto("Código do local: ");
        if (dados.procurarLocal(codigo) != null) {
            throw new IllegalArgumentException("Já existe um local com o código "
                    + codigo.toUpperCase() + ".");
        }
        String nome = consola.lerTexto("Nome: ");
        Local local;
        if (tipo == 1) {
            int capacidade = consola.lerInt("Capacidade máxima (peças): ", 1, MAXIMO);
            local = new Armazem(codigo, nome, capacidade);
        } else if (tipo == 2) {
            String localidade = consola.lerTexto("Localidade: ");
            local = new LojaFisica(codigo, nome, localidade);
        } else {
            String site = consola.lerTexto("Site: ");
            local = new LojaOnline(codigo, nome, site);
        }
        dados.getLocais().add(local);
        System.out.println("Local registado: " + local);
    }

    /**
     * Lista todos os locais.
     */
    private void listarLocais() {
        if (dados.getLocais().isEmpty()) {
            System.out.println("Ainda não há locais registados.");
            return;
        }
        for (Local local : dados.getLocais()) {
            System.out.println(local);
        }
    }

    /**
     * Dá entrada de unidades de um produto num local.
     */
    private void entrada() {
        Local local = escolherLocal("Código do local: ");
        Produto produto = escolherProduto();
        int quantidade = consola.lerInt("Quantidade a adicionar: ", 1, MAXIMO);
        local.adicionarStock(produto, quantidade);
        System.out.printf("Stock de %s em %s: %d%n", produto.getCodigo(), local.getNome(),
                local.getQuantidade(produto));
    }

    /**
     * Retira unidades de um produto de um local.
     */
    private void saida() {
        Local local = escolherLocal("Código do local: ");
        Produto produto = escolherProduto();
        int quantidade = consola.lerInt("Quantidade a retirar: ", 1, MAXIMO);
        local.removerStock(produto.getCodigo(), quantidade);
        System.out.printf("Stock de %s em %s: %d%n", produto.getCodigo(), local.getNome(),
                local.getQuantidade(produto));
    }

    /**
     * Mostra o stock de um produto em todos os locais.
     */
    private void consultar() {
        Produto produto = escolherProduto();
        int total = 0;
        for (Local local : dados.getLocais()) {
            int quantidade = local.getQuantidade(produto);
            total += quantidade;
            System.out.printf("  %-10s %-20s %d%n", local.getCodigo(), local.getNome(), quantidade);
        }
        System.out.println("Total de " + produto.getCodigo() + ": " + total);
    }

    /**
     * Lista os produtos abaixo do stock mínimo em cada local.
     */
    private void rutura() {
        boolean encontrou = false;
        for (Local local : dados.getLocais()) {
            for (String codigo : local.getCodigosProdutos()) {
                if (local.estaEmRutura(codigo)) {
                    encontrou = true;
                    System.out.printf("  %s | %s: %d (mínimo %d)%n", local.getCodigo(), codigo,
                            local.getQuantidade(codigo), local.getStockMinimo(codigo));
                }
            }
        }
        if (!encontrou) {
            System.out.println("Nenhum produto em rutura.");
        }
    }

    /**
     * Passa unidades de um local para outro. Se o destino não aceitar
     * (ex: armazém cheio), as unidades voltam à origem.
     */
    private void transferir() {
        Local origem = escolherLocal("Código do local de origem: ");
        Local destino = escolherLocal("Código do local de destino: ");
        if (origem.equals(destino)) {
            throw new IllegalArgumentException("A origem e o destino são o mesmo local.");
        }
        Produto produto = escolherProduto();
        int quantidade = consola.lerInt("Quantidade a transferir: ", 1, MAXIMO);
        origem.removerStock(produto.getCodigo(), quantidade);
        try {
            destino.adicionarStock(produto, quantidade);
        } catch (IllegalArgumentException | IllegalStateException e) {
            origem.adicionarStock(produto, quantidade);
            throw e;
        }
        System.out.printf("Transferidas %d unidade(s) de %s: %s -> %s%n", quantidade,
                produto.getCodigo(), origem.getNome(), destino.getNome());
    }

    /**
     * Mostra os locais e pede o código de um.
     *
     * @param pergunta o texto a mostrar
     * @return o local escolhido
     * @throws IllegalStateException    se ainda não houver locais
     * @throws IllegalArgumentException se o código não existir
     */
    private Local escolherLocal(String pergunta) {
        if (dados.getLocais().isEmpty()) {
            throw new IllegalStateException("Ainda não há locais. Registe um primeiro.");
        }
        listarLocais();
        String codigo = consola.lerTexto(pergunta);
        Local local = dados.procurarLocal(codigo);
        if (local == null) {
            throw new IllegalArgumentException("Local não encontrado: " + codigo);
        }
        return local;
    }

    /**
     * Pede o código de um produto do catálogo.
     *
     * @return o produto escolhido
     * @throws IllegalArgumentException se o código não existir
     */
    private Produto escolherProduto() {
        String codigo = consola.lerTexto("Código do produto: ");
        Produto produto = dados.procurarProduto(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado: " + codigo);
        }
        return produto;
    }
}
