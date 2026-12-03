package loja.venda;

import java.time.LocalDateTime;

import loja.cliente.Cliente;
import loja.cliente.Morada;
import loja.produto.Vendavel;

/**
 * Fatura: documento com os dados fiscais do cliente e o IVA discriminado.
 * <p>
 * <b>HERANÇA</b> - estende {@link Documento}. Exige um cliente identificado
 * (com NIF).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class Fatura extends Documento {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /**
     * Emite uma fatura com a data de agora.
     * <p>
     * <b>OVERLOADING 1/2</b> (construtor).
     * </p>
     *
     * @param numero    número sequencial
     * @param encomenda a encomenda paga, com cliente
     * @throws IllegalArgumentException se a encomenda não tiver cliente ou não estiver paga
     */
    public Fatura(int numero, Encomenda encomenda) {
        this(numero, encomenda, LocalDateTime.now());
    }

    /**
     * Emite uma fatura com uma data à escolha.
     * <p>
     * <b>OVERLOADING 2/2</b> (construtor).
     * </p>
     *
     * @param numero      número sequencial
     * @param encomenda   a encomenda paga, com cliente
     * @param dataEmissao data e hora de emissão
     * @throws IllegalArgumentException se a encomenda não tiver cliente ou não estiver paga
     */
    public Fatura(int numero, Encomenda encomenda, LocalDateTime dataEmissao) {
        super(numero, encomenda, dataEmissao);
        if (encomenda.getCliente() == null) {
            throw new IllegalArgumentException("A fatura exige um cliente com NIF.");
        }
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "FT"
     */
    @Override
    public String getSerie() {
        return "FT";
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "Fatura"
     */
    @Override
    public String getTipoDocumento() {
        return "Fatura";
    }

    /**
     * <b>OVERRIDING</b> - nome, NIF e morada principal do cliente.
     *
     * @return os dados fiscais do cliente
     */
    @Override
    protected String gerarDadosCliente() {
        Cliente c = encomenda.getCliente();
        Morada m = c.getMoradaPrincipal();
        return "Cliente: " + c.getNome() + "\n"
                + "NIF: " + c.getNif() + "\n"
                + "Morada: " + (m == null ? "-" : m);
    }

    /**
     * Calcula o valor sem IVA.
     *
     * @return o total sem IVA, arredondado ao cêntimo
     */
    public double getValorSemIva() {
        return Math.round(getTotal() / (1 + Vendavel.IVA) * 100.0) / 100.0;
    }

    /**
     * Calcula o valor do IVA incluído no total.
     *
     * @return o IVA em euros
     */
    public double getValorIva() {
        return Math.round((getTotal() - getValorSemIva()) * 100.0) / 100.0;
    }

    /**
     * <b>OVERRIDING</b> - acrescenta o IVA discriminado antes do rodapé
     * padrão (chama {@code super.gerarRodape()}).
     *
     * @return o rodapé com o IVA
     */
    @Override
    protected String gerarRodape() {
        return String.format("Sem IVA: %.2f€ | IVA (%.0f%%): %.2f€%n",
                getValorSemIva(), Vendavel.IVA * 100, getValorIva()) + super.gerarRodape();
    }
}
