package loja.produto;

/**
 * Camisola (malhas, t-shirts, sweats).
 * <p>
 * <b>HERANÇA</b> - estende {@link Produto}. Tem uma taxa de
 * sustentabilidade de 2% sobre o preço base, além do IVA.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Produto
 */
public class Camisola extends Produto {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Taxa de sustentabilidade aplicada às camisolas (2%). */
    public static final double TAXA_SUSTENTABILIDADE = 0.02;

    /** Tamanhos aceites. */
    private static final String[] TAMANHOS = {"XS", "S", "M", "L", "XL", "XXL"};

    /**
     * Cria uma camisola.
     *
     * @param codigo    código único
     * @param nome      nome comercial
     * @param cor       cor
     * @param tamanho   XS, S, M, L, XL ou XXL
     * @param precoBase preço sem IVA
     * @param categoria público-alvo
     * @param colecao   coleção
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Camisola(String codigo, String nome, String cor, String tamanho,
                    double precoBase, Categoria categoria, Colecao colecao) {
        super(codigo, nome, cor, tamanho, precoBase, categoria, colecao);
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Produto}.
     *
     * @return "Camisola"
     */
    @Override
    public String getTipo() {
        return "Camisola";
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
     * <b>OVERRIDING</b> - preço base + IVA (23%) + taxa de sustentabilidade (2%).
     *
     * @return o preço final, arredondado ao cêntimo
     */
    @Override
    public double calcularPrecoFinal() {
        return arredondar(precoBase * (1 + IVA + TAXA_SUSTENTABILIDADE));
    }
}
