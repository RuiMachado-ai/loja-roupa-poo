package loja.produto;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;

/**
 * Artigo de vestuário genérico vendido pela loja.
 * <p>
 * <b>CLASSE ABSTRATA</b> - não pode ser instanciada diretamente; cada tipo
 * de peça (camisola, calça, vestido, casaco) é uma subclasse que indica o
 * seu tipo e os tamanhos que aceita.
 * </p>
 * <p>
 * <b>IMPLEMENTA {@link Vendavel}</b> - dá o comportamento padrão de preço
 * (preço base + IVA), que as subclasses podem sobrepor.
 * </p>
 * <p>
 * Ao contrário do trabalho antigo, o produto <b>não guarda stock</b>: as
 * quantidades ficam em cada armazém/loja (pacote {@code stock}), porque a
 * mesma peça pode existir em vários locais.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 * @see Vendavel
 */
public abstract class Produto implements Vendavel, Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Código único do produto (ex: "CAM-001"). */
    protected final String codigo;

    /** Nome comercial do produto. */
    protected String nome;

    /** Cor do produto. */
    protected String cor;

    /** Tamanho do produto (validado por {@link #getTamanhosPermitidos()}). */
    protected String tamanho;

    /** Preço base em euros, sem IVA. */
    protected double precoBase;

    /** Público-alvo do produto. */
    protected Categoria categoria;

    /** Coleção a que o produto pertence. */
    protected Colecao colecao;

    /**
     * Cria um produto.
     *
     * @param codigo    código único (não pode ser vazio)
     * @param nome      nome comercial (não pode ser vazio)
     * @param cor       cor (não pode ser vazia)
     * @param tamanho   tamanho, tem de ser um dos {@link #getTamanhosPermitidos()}
     * @param precoBase preço sem IVA, maior que zero
     * @param categoria público-alvo (não pode ser {@code null})
     * @param colecao   coleção (não pode ser {@code null})
     * @throws IllegalArgumentException se algum parâmetro for inválido
     */
    protected Produto(String codigo, String nome, String cor, String tamanho,
                      double precoBase, Categoria categoria, Colecao colecao) {
        this.codigo = textoObrigatorio(codigo, "código").toUpperCase();
        this.nome = textoObrigatorio(nome, "nome");
        this.cor = textoObrigatorio(cor, "cor");
        setTamanho(tamanho);
        setPrecoBase(precoBase);
        this.categoria = Objects.requireNonNull(categoria, "A categoria é obrigatória.");
        this.colecao = Objects.requireNonNull(colecao, "A coleção é obrigatória.");
    }

    /**
     * Valida um campo de texto obrigatório.
     *
     * @param valor o texto a validar
     * @param campo nome do campo, usado na mensagem de erro
     * @return o texto sem espaços nas pontas
     * @throws IllegalArgumentException se o texto for nulo ou vazio
     */
    private static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
        return valor.trim();
    }

    // ═══════════════════════ MÉTODOS ABSTRATOS ═══════════════════════

    /**
     * Obtém o tipo de peça (ex: "Camisola", "Calça").
     * <p>
     * <b>MÉTODO ABSTRATO</b> - cada subclasse é obrigada a implementar.
     * </p>
     *
     * @return o tipo do produto
     */
    public abstract String getTipo();

    /**
     * Obtém os tamanhos aceites por este tipo de peça.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - camisolas usam S/M/L/XL, calças usam 36/38/40...
     * </p>
     *
     * @return os tamanhos permitidos
     */
    public abstract String[] getTamanhosPermitidos();

    // ═══════════════════════ GETTERS / SETTERS ═══════════════════════

    /**
     * Obtém o código do produto.
     *
     * @return o código único, em maiúsculas
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtém o nome comercial.
     *
     * @return o nome do produto
     */
    public String getNome() {
        return nome;
    }

    /**
     * Obtém a cor.
     *
     * @return a cor do produto
     */
    public String getCor() {
        return cor;
    }

    /**
     * Obtém o tamanho.
     *
     * @return o tamanho do produto
     */
    public String getTamanho() {
        return tamanho;
    }

    /**
     * Altera o tamanho, validando-o contra {@link #getTamanhosPermitidos()}.
     *
     * @param tamanho o novo tamanho (não distingue maiúsculas)
     * @throws IllegalArgumentException se o tamanho não for permitido
     */
    public void setTamanho(String tamanho) {
        String t = textoObrigatorio(tamanho, "tamanho").toUpperCase();
        if (!Arrays.asList(getTamanhosPermitidos()).contains(t)) {
            throw new IllegalArgumentException("Tamanho " + t + " inválido para " + getTipo()
                    + ". Permitidos: " + String.join(", ", getTamanhosPermitidos()));
        }
        this.tamanho = t;
    }

    /**
     * Obtém o preço base (sem IVA).
     *
     * @return o preço base em euros
     */
    public double getPrecoBase() {
        return precoBase;
    }

    /**
     * Altera o preço base.
     *
     * @param precoBase o novo preço sem IVA, maior que zero
     * @throws IllegalArgumentException se o preço não for positivo
     */
    public void setPrecoBase(double precoBase) {
        if (precoBase <= 0) {
            throw new IllegalArgumentException("O preço tem de ser maior que zero.");
        }
        this.precoBase = precoBase;
    }

    /**
     * Obtém a categoria (público-alvo).
     *
     * @return a categoria do produto
     */
    public Categoria getCategoria() {
        return categoria;
    }

    /**
     * Obtém a coleção.
     *
     * @return a coleção do produto
     */
    public Colecao getColecao() {
        return colecao;
    }

    /**
     * Obtém a estação do produto, que é a da sua coleção.
     *
     * @return a estação do produto
     */
    public Estacao getEstacao() {
        return colecao.getEstacao();
    }

    // ═══════════════════════ VENDAVEL ═══════════════════════

    /**
     * Calcula o preço final unitário: preço base + IVA de 23%.
     * <p>
     * Implementação padrão de {@link Vendavel}; as subclasses podem
     * sobrepor (<b>OVERRIDING</b>) para somar taxas próprias.
     * </p>
     *
     * @return o preço final com IVA, arredondado ao cêntimo
     */
    @Override
    public double calcularPrecoFinal() {
        return arredondar(precoBase * (1 + IVA));
    }

    /**
     * Descrição padrão para venda: "Tipo Nome Cor (Tamanho: X)".
     *
     * @return a descrição de venda
     */
    @Override
    public String obterDescricaoVenda() {
        return String.format("%s %s %s (Tamanho: %s)", getTipo(), nome, cor, tamanho);
    }

    /**
     * Arredonda um valor monetário a duas casas decimais.
     *
     * @param valor o valor a arredondar
     * @return o valor arredondado ao cêntimo
     */
    protected static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // ═══════════════════════ OBJECT ═══════════════════════

    /**
     * <b>OVERRIDING</b> - dois produtos são iguais se tiverem o mesmo código.
     *
     * @param o objeto a comparar
     * @return {@code true} se tiverem o mesmo código
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto)) {
            return false;
        }
        return codigo.equals(((Produto) o).codigo);
    }

    /**
     * <b>OVERRIDING</b> - coerente com {@link #equals(Object)}.
     *
     * @return o código de dispersão do produto
     */
    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    /**
     * <b>OVERRIDING</b> - representação completa do produto.
     *
     * @return código, descrição, categoria, coleção e preços formatados
     */
    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | %.2f€ (c/ IVA %.2f€)",
                codigo, obterDescricaoVenda(), categoria, colecao,
                precoBase, calcularPrecoFinal());
    }
}
