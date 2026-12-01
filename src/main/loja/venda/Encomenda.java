package loja.venda;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Encomenda ou venda feita por um cliente.
 * <p>
 * Tem várias {@link LinhaEncomenda} e passa pelos estados de
 * {@link EstadoEncomenda}. Só se podem adicionar ou remover produtos
 * enquanto está no estado CRIADA. O cliente pode ser {@code null}
 * (venda ao balcão a um consumidor final não identificado).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class Encomenda implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Formato de data usado no {@link #toString()}. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Número único da encomenda. */
    private final int numero;

    /** Cliente, ou {@code null} se for consumidor final. */
    private final Cliente cliente;

    /** Data e hora em que foi criada. */
    private final LocalDateTime data;

    /** Produtos encomendados. */
    private final List<LinhaEncomenda> linhas = new ArrayList<>();

    /** Estado atual. */
    private EstadoEncomenda estado = EstadoEncomenda.CRIADA;

    /**
     * Cria uma encomenda com a data de agora.
     * <p>
     * <b>OVERLOADING 1/2</b> (construtor).
     * </p>
     *
     * @param numero  número único (maior que zero)
     * @param cliente o cliente, ou {@code null} se não identificado
     * @throws IllegalArgumentException se o número não for positivo
     */
    public Encomenda(int numero, Cliente cliente) {
        this(numero, cliente, LocalDateTime.now());
    }

    /**
     * Cria uma encomenda com uma data à escolha (útil para dados de
     * exemplo e para testar os relatórios).
     * <p>
     * <b>OVERLOADING 2/2</b> (construtor).
     * </p>
     *
     * @param numero  número único (maior que zero)
     * @param cliente o cliente, ou {@code null} se não identificado
     * @param data    data e hora da encomenda
     * @throws IllegalArgumentException se o número não for positivo ou a data for nula
     */
    public Encomenda(int numero, Cliente cliente, LocalDateTime data) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da encomenda tem de ser positivo.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data é obrigatória.");
        }
        this.numero = numero;
        this.cliente = cliente;
        this.data = data;
    }

    /**
     * Garante que a encomenda ainda pode ser alterada.
     *
     * @throws IllegalStateException se já não estiver no estado CRIADA
     */
    private void verificarAberta() {
        if (estado != EstadoEncomenda.CRIADA) {
            throw new IllegalStateException("A encomenda já está " + estado
                    + " e não pode ser alterada.");
        }
    }

    /**
     * Adiciona um produto. Se já existir na encomenda, soma a quantidade.
     * <p>
     * <b>OVERLOADING 1/2</b> - recebe o produto e a quantidade.
     * </p>
     *
     * @param produto    o produto
     * @param quantidade a quantidade (maior que zero)
     * @throws IllegalStateException    se a encomenda já não estiver aberta
     * @throws IllegalArgumentException se o produto ou a quantidade forem inválidos
     */
    public void adicionarLinha(Produto produto, int quantidade) {
        verificarAberta();
        LinhaEncomenda existente = procurarLinha(produto == null ? null : produto.getCodigo());
        if (existente != null) {
            existente.adicionarQuantidade(quantidade);
        } else {
            linhas.add(new LinhaEncomenda(produto, quantidade));
        }
    }

    /**
     * Adiciona uma linha já criada (ex: com desconto já definido).
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe um objeto {@link LinhaEncomenda}.
     * </p>
     *
     * @param linha a linha a adicionar
     * @throws IllegalStateException    se a encomenda já não estiver aberta
     * @throws IllegalArgumentException se a linha for nula ou o produto já existir
     */
    public void adicionarLinha(LinhaEncomenda linha) {
        verificarAberta();
        if (linha == null) {
            throw new IllegalArgumentException("A linha não pode ser nula.");
        }
        if (procurarLinha(linha.getProduto().getCodigo()) != null) {
            throw new IllegalArgumentException("O produto já está na encomenda.");
        }
        linhas.add(linha);
    }

    /**
     * Remove o produto com o código dado.
     *
     * @param codigoProduto o código do produto
     * @return {@code true} se existia e foi removido
     * @throws IllegalStateException se a encomenda já não estiver aberta
     */
    public boolean removerLinha(String codigoProduto) {
        verificarAberta();
        LinhaEncomenda linha = procurarLinha(codigoProduto);
        return linha != null && linhas.remove(linha);
    }

    /**
     * Procura a linha de um produto.
     *
     * @param codigoProduto o código do produto (não distingue maiúsculas)
     * @return a linha, ou {@code null} se o produto não estiver na encomenda
     */
    public LinhaEncomenda procurarLinha(String codigoProduto) {
        if (codigoProduto == null) {
            return null;
        }
        for (LinhaEncomenda l : linhas) {
            if (l.getProduto().getCodigo().equalsIgnoreCase(codigoProduto)) {
                return l;
            }
        }
        return null;
    }

    /**
     * Muda o estado da encomenda, respeitando as regras de {@link EstadoEncomenda}.
     *
     * @param novo o novo estado
     * @throws IllegalStateException se a mudança não for permitida ou se
     *                               se tentar pagar uma encomenda vazia
     */
    public void mudarEstado(EstadoEncomenda novo) {
        if (!estado.podeMudarPara(novo)) {
            throw new IllegalStateException("Não é possível passar de " + estado + " para " + novo + ".");
        }
        if (novo == EstadoEncomenda.PAGA && linhas.isEmpty()) {
            throw new IllegalStateException("Não é possível pagar uma encomenda vazia.");
        }
        estado = novo;
    }

    /**
     * Calcula o total da encomenda (soma dos subtotais, com IVA e descontos).
     *
     * @return o total em euros, arredondado ao cêntimo
     */
    public double getTotal() {
        double total = 0;
        for (LinhaEncomenda l : linhas) {
            total += l.getSubtotal();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Conta o número total de peças.
     *
     * @return a soma das quantidades de todas as linhas
     */
    public int getQuantidadeTotal() {
        int total = 0;
        for (LinhaEncomenda l : linhas) {
            total += l.getQuantidade();
        }
        return total;
    }

    /**
     * Obtém o número.
     *
     * @return o número da encomenda
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Obtém o cliente.
     *
     * @return o cliente, ou {@code null} se for consumidor final
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Obtém a data.
     *
     * @return a data e hora da encomenda
     */
    public LocalDateTime getData() {
        return data;
    }

    /**
     * Obtém o estado atual.
     *
     * @return o estado da encomenda
     */
    public EstadoEncomenda getEstado() {
        return estado;
    }

    /**
     * Obtém as linhas (só leitura).
     *
     * @return lista não modificável das linhas
     */
    public List<LinhaEncomenda> getLinhas() {
        return Collections.unmodifiableList(linhas);
    }

    /**
     * <b>OVERRIDING</b> - resumo da encomenda numa linha.
     *
     * @return número, data, cliente, estado, peças e total
     */
    @Override
    public String toString() {
        String nomeCliente = cliente == null ? "Consumidor final" : cliente.getNome();
        return String.format("Encomenda #%d | %s | %s | %s | %d peça(s) | %.2f€",
                numero, data.format(FORMATO_DATA), nomeCliente, estado,
                getQuantidadeTotal(), getTotal());
    }
}
