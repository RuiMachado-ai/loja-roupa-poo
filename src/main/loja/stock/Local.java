package loja.stock;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import loja.produto.Produto;

/**
 * Local onde existe stock de roupa: armazém, loja física ou loja online.
 * <p>
 * <b>CLASSE ABSTRATA</b> - guarda as quantidades de cada produto
 * (código do produto → unidades) e o stock mínimo de cada um. Cada
 * subclasse indica o seu tipo, se vende ao público e o stock mínimo
 * padrão.
 * </p>
 * <p>
 * No trabalho antigo o stock era um {@code int} dentro do produto; aqui
 * fica por local, porque a mesma peça pode estar em vários sítios.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 * @see Armazem
 * @see LojaFisica
 * @see LojaOnline
 */
public abstract class Local implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Código único do local (ex: "ARM-01"). */
    protected final String codigo;

    /** Nome do local. */
    protected final String nome;

    /** Unidades em stock por código de produto. */
    protected final Map<String, Integer> stock = new HashMap<>();

    /** Stock mínimo definido para cada produto (se não houver, usa o padrão). */
    protected final Map<String, Integer> stockMinimo = new HashMap<>();

    /**
     * Cria um local.
     *
     * @param codigo código único (obrigatório)
     * @param nome   nome do local (obrigatório)
     * @throws IllegalArgumentException se algum dado for vazio
     */
    protected Local(String codigo, String nome) {
        if (codigo == null || codigo.isBlank() || nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Código e nome do local são obrigatórios.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
    }

    /**
     * Normaliza o código de um produto (sem espaços, em maiúsculas).
     *
     * @param codigoProduto o código
     * @return o código normalizado
     * @throws IllegalArgumentException se o código for vazio
     */
    protected static String normalizar(String codigoProduto) {
        if (codigoProduto == null || codigoProduto.isBlank()) {
            throw new IllegalArgumentException("O código do produto é obrigatório.");
        }
        return codigoProduto.trim().toUpperCase();
    }

    // ═══════════════════════ MÉTODOS ABSTRATOS ═══════════════════════

    /**
     * Obtém o tipo de local.
     * <p>
     * <b>MÉTODO ABSTRATO</b>.
     * </p>
     *
     * @return ex: "Armazém", "Loja física", "Loja online"
     */
    public abstract String getTipo();

    /**
     * Indica se neste local se pode vender diretamente ao cliente.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - um armazém não vende, as lojas sim.
     * </p>
     *
     * @return {@code true} se vende ao público
     */
    public abstract boolean vendeAoPublico();

    /**
     * Stock mínimo usado quando não foi definido um para o produto.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - um armazém precisa de mais reserva do que uma loja.
     * </p>
     *
     * @return o stock mínimo padrão
     */
    public abstract int getStockMinimoPadrao();

    // ═══════════════════════ STOCK ═══════════════════════

    /**
     * Dá entrada de unidades de um produto.
     * <p>
     * <b>OVERLOADING 1/2</b> - recebe o código do produto.
     * As subclasses podem sobrepor para acrescentar regras (ex: capacidade).
     * </p>
     *
     * @param codigoProduto o código do produto
     * @param quantidade    unidades a adicionar (maior que zero)
     * @throws IllegalArgumentException se a quantidade não for positiva
     */
    public void adicionarStock(String codigoProduto, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade tem de ser positiva.");
        }
        stock.merge(normalizar(codigoProduto), quantidade, Integer::sum);
    }

    /**
     * Dá entrada de unidades de um produto.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o objeto {@link Produto}.
     * </p>
     *
     * @param produto    o produto
     * @param quantidade unidades a adicionar (maior que zero)
     * @throws IllegalArgumentException se o produto for nulo ou a quantidade inválida
     */
    public void adicionarStock(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto é obrigatório.");
        }
        adicionarStock(produto.getCodigo(), quantidade);
    }

    /**
     * Retira unidades de um produto (venda, transferência...).
     *
     * @param codigoProduto o código do produto
     * @param quantidade    unidades a retirar (maior que zero)
     * @throws IllegalArgumentException se a quantidade não for positiva
     * @throws IllegalStateException    se não houver stock suficiente
     */
    public void removerStock(String codigoProduto, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade tem de ser positiva.");
        }
        String codigoP = normalizar(codigoProduto);
        int atual = getQuantidade(codigoP);
        if (quantidade > atual) {
            throw new IllegalStateException(String.format(
                    "Stock insuficiente de %s em %s: tem %d, pedido %d.",
                    codigoP, nome, atual, quantidade));
        }
        stock.put(codigoP, atual - quantidade);
    }

    /**
     * Obtém as unidades de um produto.
     * <p>
     * <b>OVERLOADING 1/2</b> - recebe o código.
     * </p>
     *
     * @param codigoProduto o código do produto
     * @return as unidades em stock (0 se não existir)
     */
    public int getQuantidade(String codigoProduto) {
        return stock.getOrDefault(normalizar(codigoProduto), 0);
    }

    /**
     * Obtém as unidades de um produto.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o objeto {@link Produto}.
     * </p>
     *
     * @param produto o produto
     * @return as unidades em stock (0 se não existir)
     */
    public int getQuantidade(Produto produto) {
        return getQuantidade(produto.getCodigo());
    }

    /**
     * Verifica se há pelo menos uma quantidade de um produto.
     *
     * @param codigoProduto o código do produto
     * @param quantidade    unidades pretendidas
     * @return {@code true} se houver stock suficiente
     */
    public boolean temStock(String codigoProduto, int quantidade) {
        return getQuantidade(codigoProduto) >= quantidade;
    }

    /**
     * Define o stock mínimo de um produto neste local.
     *
     * @param codigoProduto o código do produto
     * @param minimo        o mínimo (0 ou mais)
     * @throws IllegalArgumentException se o mínimo for negativo
     */
    public void definirStockMinimo(String codigoProduto, int minimo) {
        if (minimo < 0) {
            throw new IllegalArgumentException("O stock mínimo não pode ser negativo.");
        }
        stockMinimo.put(normalizar(codigoProduto), minimo);
    }

    /**
     * Obtém o stock mínimo de um produto (o definido, ou o padrão do local).
     *
     * @param codigoProduto o código do produto
     * @return o stock mínimo
     */
    public int getStockMinimo(String codigoProduto) {
        return stockMinimo.getOrDefault(normalizar(codigoProduto), getStockMinimoPadrao());
    }

    /**
     * Verifica se um produto está abaixo do mínimo (rutura).
     *
     * @param codigoProduto o código do produto
     * @return {@code true} se as unidades forem menores que o mínimo
     */
    public boolean estaEmRutura(String codigoProduto) {
        return getQuantidade(codigoProduto) < getStockMinimo(codigoProduto);
    }

    /**
     * Obtém os códigos dos produtos que já tiveram stock neste local.
     *
     * @return conjunto não modificável de códigos
     */
    public Set<String> getCodigosProdutos() {
        return Collections.unmodifiableSet(stock.keySet());
    }

    /**
     * Soma todas as unidades do local.
     *
     * @return o total de peças em stock
     */
    public int getTotalUnidades() {
        int total = 0;
        for (int q : stock.values()) {
            total += q;
        }
        return total;
    }

    // ═══════════════════════ GETTERS / OBJECT ═══════════════════════

    /**
     * Obtém o código.
     *
     * @return o código do local, em maiúsculas
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtém o nome.
     *
     * @return o nome do local
     */
    public String getNome() {
        return nome;
    }

    /**
     * <b>OVERRIDING</b> - dois locais são iguais se tiverem o mesmo código.
     *
     * @param o objeto a comparar
     * @return {@code true} se tiverem o mesmo código
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Local)) {
            return false;
        }
        return codigo.equals(((Local) o).codigo);
    }

    /**
     * <b>OVERRIDING</b> - coerente com {@link #equals(Object)}.
     *
     * @return o código de dispersão
     */
    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    /**
     * <b>OVERRIDING</b> - resumo do local.
     *
     * @return tipo, código, nome e total de unidades
     */
    @Override
    public String toString() {
        return String.format("%s [%s] %s | %d peça(s) em stock",
                getTipo(), codigo, nome, getTotalUnidades());
    }
}
