package loja.stock;

/**
 * Loja física, onde os clientes compram ao balcão.
 * <p>
 * <b>HERANÇA</b> - estende {@link Local} e acrescenta a localidade.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class LojaFisica extends Local {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Localidade da loja (ex: "Covilhã"). */
    private final String localidade;

    /**
     * Cria uma loja física.
     *
     * @param codigo     código único
     * @param nome       nome da loja
     * @param localidade localidade (obrigatória)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public LojaFisica(String codigo, String nome, String localidade) {
        super(codigo, nome);
        if (localidade == null || localidade.isBlank()) {
            throw new IllegalArgumentException("A localidade é obrigatória.");
        }
        this.localidade = localidade.trim();
    }

    /**
     * Obtém a localidade.
     *
     * @return a localidade da loja
     */
    public String getLocalidade() {
        return localidade;
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "Loja física"
     */
    @Override
    public String getTipo() {
        return "Loja física";
    }

    /**
     * <b>OVERRIDING</b> - vende ao balcão.
     *
     * @return {@code true}
     */
    @Override
    public boolean vendeAoPublico() {
        return true;
    }

    /**
     * <b>OVERRIDING</b> - a loja precisa de poucas peças de cada.
     *
     * @return 5
     */
    @Override
    public int getStockMinimoPadrao() {
        return 5;
    }

    /**
     * <b>OVERRIDING</b> - acrescenta a localidade.
     *
     * @return resumo com a localidade
     */
    @Override
    public String toString() {
        return super.toString() + " (" + localidade + ")";
    }
}
