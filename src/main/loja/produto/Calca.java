package loja.produto;

/**
 * Calça (jeans, chinos, calças de fato).
 * <p>
 * <b>HERANÇA</b> - estende {@link Produto}. Usa tamanhos numéricos
 * e indica o tipo de corte.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Produto
 */
public class Calca extends Produto {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Tamanhos aceites. */
    private static final String[] TAMANHOS = {"34", "36", "38", "40", "42", "44", "46", "48"};

    /** Tipo de corte (ex: "Slim", "Regular", "Largo"). */
    private final String corte;

    /**
     * Cria uma calça com o corte indicado.
     * <p>
     * <b>OVERLOADING 1/2</b> (construtor).
     * </p>
     *
     * @param codigo    código único
     * @param nome      nome comercial
     * @param cor       cor
     * @param tamanho   34 a 48 (números pares)
     * @param precoBase preço sem IVA
     * @param categoria público-alvo
     * @param colecao   coleção
     * @param corte     tipo de corte (ex: "Slim")
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Calca(String codigo, String nome, String cor, String tamanho, double precoBase,
                 Categoria categoria, Colecao colecao, String corte) {
        super(codigo, nome, cor, tamanho, precoBase, categoria, colecao);
        this.corte = (corte == null || corte.isBlank()) ? "Regular" : corte.trim();
    }

    /**
     * Cria uma calça de corte "Regular".
     * <p>
     * <b>OVERLOADING 2/2</b> (construtor) - sem o corte.
     * </p>
     *
     * @param codigo    código único
     * @param nome      nome comercial
     * @param cor       cor
     * @param tamanho   34 a 48 (números pares)
     * @param precoBase preço sem IVA
     * @param categoria público-alvo
     * @param colecao   coleção
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Calca(String codigo, String nome, String cor, String tamanho, double precoBase,
                 Categoria categoria, Colecao colecao) {
        this(codigo, nome, cor, tamanho, precoBase, categoria, colecao, "Regular");
    }

    /**
     * Obtém o corte.
     *
     * @return o tipo de corte
     */
    public String getCorte() {
        return corte;
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Produto}.
     *
     * @return "Calça"
     */
    @Override
    public String getTipo() {
        return "Calça";
    }

    /**
     * <b>OVERRIDING</b> - tamanhos numéricos.
     *
     * @return 34 a 48
     */
    @Override
    public String[] getTamanhosPermitidos() {
        return TAMANHOS.clone();
    }

    /**
     * <b>OVERRIDING</b> - acrescenta o corte à descrição.
     *
     * @return ex: "Calça Jeans Azul, corte Slim (Tamanho: 40)"
     */
    @Override
    public String obterDescricaoVenda() {
        return String.format("Calça %s %s, corte %s (Tamanho: %s)", nome, cor, corte, tamanho);
    }
}
