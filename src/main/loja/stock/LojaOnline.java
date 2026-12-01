package loja.stock;

/**
 * Loja online (e-commerce). As encomendas feitas aqui são enviadas ao
 * cliente por transportadora.
 * <p>
 * <b>HERANÇA</b> - estende {@link Local} e acrescenta o endereço do site.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class LojaOnline extends Local {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Endereço do site (ex: "www.loja.pt"). */
    private final String site;

    /**
     * Cria uma loja online.
     *
     * @param codigo código único
     * @param nome   nome da loja
     * @param site   endereço do site (obrigatório)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public LojaOnline(String codigo, String nome, String site) {
        super(codigo, nome);
        if (site == null || site.isBlank()) {
            throw new IllegalArgumentException("O site é obrigatório.");
        }
        this.site = site.trim();
    }

    /**
     * Obtém o site.
     *
     * @return o endereço do site
     */
    public String getSite() {
        return site;
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "Loja online"
     */
    @Override
    public String getTipo() {
        return "Loja online";
    }

    /**
     * <b>OVERRIDING</b> - vende pela internet.
     *
     * @return {@code true}
     */
    @Override
    public boolean vendeAoPublico() {
        return true;
    }

    /**
     * <b>OVERRIDING</b> - vende para todo o país, precisa de mais reserva que uma loja.
     *
     * @return 10
     */
    @Override
    public int getStockMinimoPadrao() {
        return 10;
    }

    /**
     * <b>OVERRIDING</b> - acrescenta o site.
     *
     * @return resumo com o site
     */
    @Override
    public String toString() {
        return super.toString() + " (" + site + ")";
    }
}
