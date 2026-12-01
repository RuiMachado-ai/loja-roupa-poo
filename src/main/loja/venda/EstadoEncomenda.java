package loja.venda;

/**
 * Estados por que passa uma encomenda, desde que é criada até ser entregue.
 * <p>
 * Cada estado sabe para que estados pode avançar ({@link #podeMudarPara}),
 * o que impede saltos impossíveis (ex: de CRIADA para ENTREGUE).
 * </p>
 * <pre>
 * CRIADA → PAGA → EM_PREPARACAO → ENVIADA → ENTREGUE
 *   └──────┴──→ CANCELADA
 * </pre>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public enum EstadoEncomenda {

    /** Encomenda aberta: ainda se podem adicionar produtos. */
    CRIADA("Criada"),

    /** Paga pelo cliente. Numa venda ao balcão termina aqui. */
    PAGA("Paga"),

    /** A ser preparada para envio. */
    EM_PREPARACAO("Em preparação"),

    /** Entregue à transportadora. */
    ENVIADA("Enviada"),

    /** Recebida pelo cliente (estado final). */
    ENTREGUE("Entregue"),

    /** Cancelada (estado final). */
    CANCELADA("Cancelada");

    /** Nome apresentado ao utilizador. */
    private final String descricao;

    /**
     * Construtor do enum.
     *
     * @param descricao nome apresentado ao utilizador
     */
    EstadoEncomenda(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Verifica se a encomenda pode passar deste estado para outro.
     *
     * @param novo o estado pretendido
     * @return {@code true} se a mudança for permitida
     */
    public boolean podeMudarPara(EstadoEncomenda novo) {
        switch (this) {
            case CRIADA:
                return novo == PAGA || novo == CANCELADA;
            case PAGA:
                return novo == EM_PREPARACAO || novo == CANCELADA;
            case EM_PREPARACAO:
                return novo == ENVIADA;
            case ENVIADA:
                return novo == ENTREGUE;
            default:
                return false;
        }
    }

    /**
     * Indica se a encomenda já foi paga (e conta para a faturação).
     *
     * @return {@code true} para PAGA, EM_PREPARACAO, ENVIADA e ENTREGUE
     */
    public boolean estaPaga() {
        return this != CRIADA && this != CANCELADA;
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
