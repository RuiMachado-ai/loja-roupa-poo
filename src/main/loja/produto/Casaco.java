package loja.produto;

/**
 * Casaco (blusões, parkas, sobretudos).
 * <p>
 * <b>HERANÇA</b> - estende {@link Produto}. Os casacos impermeáveis têm
 * um acréscimo de 5% pelo tratamento do tecido.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Produto
 */
public class Casaco extends Produto {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Acréscimo dos casacos impermeáveis (5%). */
    public static final double TAXA_IMPERMEAVEL = 0.05;

    /** Tamanhos aceites. */
    private static final String[] TAMANHOS = {"XS", "S", "M", "L", "XL", "XXL"};

    /** {@code true} se o casaco for impermeável. */
    private final boolean impermeavel;

    /**
     * Cria um casaco.
     *
     * @param codigo      código único
     * @param nome        nome comercial
     * @param cor         cor
     * @param tamanho     XS, S, M, L, XL ou XXL
     * @param precoBase   preço sem IVA
     * @param categoria   público-alvo
     * @param colecao     coleção
     * @param impermeavel {@code true} se for impermeável
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Casaco(String codigo, String nome, String cor, String tamanho, double precoBase,
                  Categoria categoria, Colecao colecao, boolean impermeavel) {
        super(codigo, nome, cor, tamanho, precoBase, categoria, colecao);
        this.impermeavel = impermeavel;
    }

    /**
     * Indica se é impermeável.
     *
     * @return {@code true} se for impermeável
     */
    public boolean isImpermeavel() {
        return impermeavel;
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Produto}.
     *
     * @return "Casaco"
     */
    @Override
    public String getTipo() {
        return "Casaco";
    }

    /**
     * <b>OVERRIDING</b> - tamanhos de letra.
     *
     * @return XS, S, M, L, XL, XXL
     */
    @Override
    public String[] getTamanhosPermitidos() {
        return TAMANHOS.clone();
    }

    /**
     * <b>OVERRIDING</b> - se for impermeável, soma 5% ao preço com IVA
     * (reaproveita o cálculo da classe pai com {@code super}).
     *
     * @return o preço final, arredondado ao cêntimo
     */
    @Override
    public double calcularPrecoFinal() {
        double preco = super.calcularPrecoFinal();
        return impermeavel ? arredondar(preco * (1 + TAXA_IMPERMEAVEL)) : preco;
    }

    /**
     * <b>OVERRIDING</b> - indica se é impermeável.
     *
     * @return ex: "Casaco Parka Preto impermeável (Tamanho: L)"
     */
    @Override
    public String obterDescricaoVenda() {
        return String.format("Casaco %s %s%s (Tamanho: %s)",
                nome, cor, impermeavel ? " impermeável" : "", tamanho);
    }
}
