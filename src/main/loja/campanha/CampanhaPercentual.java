package loja.campanha;

import java.time.LocalDate;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Campanha com a mesma percentagem de desconto em toda a loja
 * (ex: "Black Friday: 20% em tudo").
 * <p>
 * <b>HERANÇA</b> - estende {@link Campanha}.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class CampanhaPercentual extends Campanha {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Percentagem de desconto (0-100). */
    private final double percentagem;

    /**
     * Cria uma campanha de desconto geral.
     *
     * @param codigo      código único
     * @param nome        nome da campanha
     * @param dataInicio  primeiro dia
     * @param dataFim     último dia
     * @param percentagem percentagem de desconto (0 a 100)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public CampanhaPercentual(String codigo, String nome, LocalDate dataInicio,
                              LocalDate dataFim, double percentagem) {
        super(codigo, nome, dataInicio, dataFim);
        this.percentagem = validarPercentagem(percentagem);
    }

    /**
     * <b>OVERRIDING</b> - aplica-se a todos os produtos e clientes.
     *
     * @param produto o produto
     * @param cliente o cliente (pode ser {@code null})
     * @return sempre {@code true}
     */
    @Override
    public boolean aplicaA(Produto produto, Cliente cliente) {
        return true;
    }

    /**
     * <b>OVERRIDING</b> - percentagem fixa.
     *
     * @param cliente o cliente (ignorado)
     * @return a percentagem da campanha
     */
    @Override
    public double getPercentagem(Cliente cliente) {
        return percentagem;
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return texto como "20% em tudo"
     */
    @Override
    public String getDescricaoRegra() {
        return String.format("%.0f%% em tudo", percentagem);
    }
}
