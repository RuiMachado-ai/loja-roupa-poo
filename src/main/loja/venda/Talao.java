package loja.venda;

import java.time.LocalDateTime;

import loja.cliente.Cliente;

/**
 * Talão de venda: documento simplificado, para vendas ao balcão.
 * <p>
 * <b>HERANÇA</b> - estende {@link Documento}. Ao contrário da
 * {@link Fatura}, não exige cliente.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class Talao extends Documento {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /**
     * Emite um talão com a data de agora.
     *
     * @param numero    número sequencial
     * @param encomenda a encomenda paga
     * @throws IllegalArgumentException se a encomenda não estiver paga
     */
    public Talao(int numero, Encomenda encomenda) {
        super(numero, encomenda, LocalDateTime.now());
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "TL"
     */
    @Override
    public String getSerie() {
        return "TL";
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return "Talão"
     */
    @Override
    public String getTipoDocumento() {
        return "Talão";
    }

    /**
     * <b>OVERRIDING</b> - só o NIF, se o cliente estiver identificado.
     *
     * @return "Consumidor final" ou o NIF do cliente
     */
    @Override
    protected String gerarDadosCliente() {
        Cliente c = encomenda.getCliente();
        return c == null ? "Consumidor final" : "NIF: " + c.getNif();
    }
}
