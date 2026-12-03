package loja.cliente;

/**
 * Nível do programa de fidelização, definido pelos pontos acumulados.
 * <p>
 * Cada nível dá direito a uma percentagem de desconto, usada pelas
 * campanhas de fidelização.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public enum NivelFidelizacao {

    /** Nível inicial, sem desconto. */
    BRONZE("Bronze", 0, 0.0),

    /** A partir de 500 pontos: 5% de desconto. */
    PRATA("Prata", 500, 5.0),

    /** A partir de 1500 pontos: 10% de desconto. */
    OURO("Ouro", 1500, 10.0);

    /** Nome apresentado ao utilizador. */
    private final String descricao;

    /** Pontos mínimos para chegar a este nível. */
    private final int pontosMinimos;

    /** Percentagem de desconto deste nível. */
    private final double descontoPercentual;

    /**
     * Construtor do enum.
     *
     * @param descricao          nome apresentado ao utilizador
     * @param pontosMinimos      pontos mínimos do nível
     * @param descontoPercentual percentagem de desconto do nível
     */
    NivelFidelizacao(String descricao, int pontosMinimos, double descontoPercentual) {
        this.descricao = descricao;
        this.pontosMinimos = pontosMinimos;
        this.descontoPercentual = descontoPercentual;
    }

    /**
     * Descobre o nível correspondente a um número de pontos.
     *
     * @param pontos os pontos acumulados
     * @return o nível mais alto cujo mínimo é atingido
     */
    public static NivelFidelizacao paraPontos(int pontos) {
        NivelFidelizacao resultado = BRONZE;
        for (NivelFidelizacao nivel : values()) {
            if (pontos >= nivel.pontosMinimos) {
                resultado = nivel;
            }
        }
        return resultado;
    }

    /**
     * Obtém os pontos mínimos do nível.
     *
     * @return os pontos mínimos
     */
    public int getPontosMinimos() {
        return pontosMinimos;
    }

    /**
     * Obtém a percentagem de desconto do nível.
     *
     * @return a percentagem de desconto (0-100)
     */
    public double getDescontoPercentual() {
        return descontoPercentual;
    }

    /**
     * <b>OVERRIDING</b> - devolve o nome legível em vez do nome da constante.
     *
     * @return o nome legível do nível
     */
    @Override
    public String toString() {
        return descricao;
    }
}
