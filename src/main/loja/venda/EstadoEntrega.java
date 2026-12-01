package loja.venda;

/**
 * Estado de uma entrega ao domicílio.
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public enum EstadoEntrega {

    /** Planeada, ainda não saiu do armazém. */
    PENDENTE("Pendente"),

    /** Com a transportadora. */
    EM_TRANSITO("Em trânsito"),

    /** Recebida pelo cliente. */
    ENTREGUE("Entregue"),

    /** Devolvida ao remetente (cliente ausente, morada errada...). */
    DEVOLVIDA("Devolvida");

    /** Nome apresentado ao utilizador. */
    private final String descricao;

    /**
     * Construtor do enum.
     *
     * @param descricao nome apresentado ao utilizador
     */
    EstadoEntrega(String descricao) {
        this.descricao = descricao;
    }

    /**
     * <b>OVERRIDING</b> - devolve o nome legível em vez do nome da constante.
     *
     * @return o nome legível do estado
     */
    @Override
    public String toString() {
        return descricao;
    }
}
