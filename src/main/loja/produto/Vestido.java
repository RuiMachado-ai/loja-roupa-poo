package loja.produto;

/**
 * Vestido.
 * <p>
 * <b>HERANÇA</b> - estende {@link Produto}. Pode ser curto ou comprido.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Produto
 */
public class Vestido extends Produto {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Tamanhos aceites. */
    private static final String[] TAMANHOS = {"XS", "S", "M", "L", "XL"};

    /** {@code true} se for comprido, {@code false} se for curto. */
    private final boolean comprido;

    /**
     * Cria um vestido.
     *
     * @param codigo    código único
     * @param nome      nome comercial
     * @param cor       cor
     * @param tamanho   XS, S, M, L ou XL
     * @param precoBase preço sem IVA
     * @param categoria público-alvo
     * @param colecao   coleção
     * @param comprido  {@code true} se for comprido
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Vestido(String codigo, String nome, String cor, String tamanho, double precoBase,
                   Categoria categoria, Colecao colecao, boolean comprido) {
        super(codigo, nome, cor, tamanho, precoBase, categoria, colecao);
        this.comprido = comprido;
    }

    /**
     * Indica se é comprido.
     *
     * @return {@code true} se for comprido
     */
    public boolean isComprido() {
        return comprido;
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Produto}.
     *
     * @return "Vestido"
     */
    @Override
    public String getTipo() {
        return "Vestido";
    }

    /**
     * <b>OVERRIDING</b> - tamanhos de letra (sem XXL).
     *
     * @return XS, S, M, L, XL
     */
    @Override
    public String[] getTamanhosPermitidos() {
        return TAMANHOS.clone();
    }

    /**
     * <b>OVERRIDING</b> - indica se é curto ou comprido.
     *
     * @return ex: "Vestido comprido Floral Verde (Tamanho: M)"
     */
    @Override
    public String obterDescricaoVenda() {
        return String.format("Vestido %s %s %s (Tamanho: %s)",
                comprido ? "comprido" : "curto", nome, cor, tamanho);
    }
}
