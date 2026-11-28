package loja.produto;

/**
 * Estação do ano a que um produto ou coleção se destina.
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public enum Estacao {

    /** Primavera. */
    PRIMAVERA("Primavera"),

    /** Verão. */
    VERAO("Verão"),

    /** Outono. */
    OUTONO("Outono"),

    /** Inverno. */
    INVERNO("Inverno"),

    /** Produto sem estação definida (básicos, intemporais). */
    TODO_O_ANO("Todo o ano");

    /** Nome apresentado ao utilizador. */
    private final String descricao;

    /**
     * Construtor do enum.
     *
     * @param descricao nome apresentado ao utilizador
     */
    Estacao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Obtém o nome da estação para apresentar ao utilizador.
     *
     * @return o nome legível da estação
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * <b>OVERRIDING</b> - devolve o nome legível em vez do nome da constante.
     *
     * @return o nome legível da estação
     */
    @Override
    public String toString() {
        return descricao;
    }
}
