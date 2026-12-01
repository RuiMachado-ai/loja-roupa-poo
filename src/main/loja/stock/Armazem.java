package loja.stock;

/**
 * Armazém: guarda stock de reserva, não vende ao público.
 * <p>
 * <b>HERANÇA</b> - estende {@link Local} e acrescenta uma capacidade
 * máxima de peças.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class Armazem extends Local {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Número máximo de peças que o armazém consegue guardar. */
    private final int capacidadeMaxima;

    /**
     * Cria um armazém.
     *
     * @param codigo           código único
     * @param nome             nome do armazém
     * @param capacidadeMaxima número máximo de peças (maior que zero)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Armazem(String codigo, String nome, int capacidadeMaxima) {
        super(codigo, nome);
        if (capacidadeMaxima <= 0) {
            throw new IllegalArgumentException("A capacidade tem de ser positiva.");
        }
        this.capacidadeMaxima = capacidadeMaxima;
    }

    /**
     * Obtém a capacidade máxima.
     *
     * @return o número máximo de peças
     */
    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    /**
     * Calcula o espaço livre.
     *
     * @return quantas peças ainda cabem
     */
    public int getEspacoLivre() {
        return capacidadeMaxima - getTotalUnidades();
    }

    /**
     * <b>OVERRIDING</b> - verifica a capacidade antes de dar entrada e
     * depois usa a versão da classe pai ({@code super}).
     *
     * @param codigoProduto o código do produto
     * @param quantidade    unidades a adicionar
     * @throws IllegalStateException se não houver espaço
     */
    @Override
    public void adicionarStock(String codigoProduto, int quantidade) {
        if (quantidade > getEspacoLivre()) {
            throw new IllegalStateException(String.format(
                    "Sem espaço em %s: livre %d, pedido %d.", nome, getEspacoLivre(), quantidade));
        }
        super.adicionarStock(codigoProduto, quantidade);
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "Armazém"
     */
    @Override
    public String getTipo() {
        return "Armazém";
    }

    /**
     * <b>OVERRIDING</b> - o armazém não vende diretamente.
     *
     * @return {@code false}
     */
    @Override
    public boolean vendeAoPublico() {
        return false;
    }

    /**
     * <b>OVERRIDING</b> - o armazém guarda mais reserva.
     *
     * @return 20
     */
    @Override
    public int getStockMinimoPadrao() {
        return 20;
    }

    /**
     * <b>OVERRIDING</b> - acrescenta a ocupação.
     *
     * @return resumo com a ocupação do armazém
     */
    @Override
    public String toString() {
        return super.toString() + String.format(" (capacidade %d)", capacidadeMaxima);
    }
}
