package loja.venda;

import java.io.Serializable;
import java.time.LocalDate;

import loja.cliente.Morada;

/**
 * Entrega ao domicílio de uma encomenda (logística).
 * <p>
 * Ao mudar o estado da entrega, muda também o estado da encomenda:
 * expedir passa-a a ENVIADA e confirmar a entrega passa-a a ENTREGUE.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 * @see Encomenda
 */
public class Entrega implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Encomenda a entregar. */
    private final Encomenda encomenda;

    /** Morada de entrega. */
    private final Morada morada;

    /** Nome da transportadora (ex: "CTT"). */
    private final String transportadora;

    /** Data prevista de entrega. */
    private LocalDate dataPrevista;

    /** Data em que foi entregue, ou {@code null} se ainda não foi. */
    private LocalDate dataEntrega;

    /** Estado atual da entrega. */
    private EstadoEntrega estado = EstadoEntrega.PENDENTE;

    /**
     * Planeia uma entrega.
     *
     * @param encomenda      a encomenda (já paga)
     * @param morada         a morada de entrega
     * @param transportadora a transportadora
     * @param dataPrevista   a data prevista de entrega
     * @throws IllegalArgumentException se algum dado faltar ou a encomenda não estiver paga
     */
    public Entrega(Encomenda encomenda, Morada morada, String transportadora,
                   LocalDate dataPrevista) {
        if (encomenda == null || morada == null || dataPrevista == null) {
            throw new IllegalArgumentException("Encomenda, morada e data prevista são obrigatórias.");
        }
        if (!encomenda.getEstado().estaPaga()) {
            throw new IllegalArgumentException("Só se podem enviar encomendas pagas.");
        }
        if (transportadora == null || transportadora.isBlank()) {
            throw new IllegalArgumentException("A transportadora é obrigatória.");
        }
        this.encomenda = encomenda;
        this.morada = morada;
        this.transportadora = transportadora.trim();
        this.dataPrevista = dataPrevista;
    }

    /**
     * Garante que a entrega está no estado esperado.
     *
     * @param esperado o estado em que tem de estar
     * @throws IllegalStateException se estiver noutro estado
     */
    private void verificarEstado(EstadoEntrega esperado) {
        if (estado != esperado) {
            throw new IllegalStateException("A entrega está " + estado + ".");
        }
    }

    /**
     * Entrega a encomenda à transportadora.
     * <p>
     * Se a encomenda ainda estiver PAGA, passa primeiro por EM_PREPARACAO;
     * depois fica ENVIADA.
     * </p>
     *
     * @throws IllegalStateException se a entrega não estiver PENDENTE
     */
    public void expedir() {
        verificarEstado(EstadoEntrega.PENDENTE);
        if (encomenda.getEstado() == EstadoEncomenda.PAGA) {
            encomenda.mudarEstado(EstadoEncomenda.EM_PREPARACAO);
        }
        encomenda.mudarEstado(EstadoEncomenda.ENVIADA);
        estado = EstadoEntrega.EM_TRANSITO;
    }

    /**
     * Confirma que o cliente recebeu a encomenda hoje.
     * <p>
     * <b>OVERLOADING 1/2</b> - usa a data de hoje.
     * </p>
     *
     * @throws IllegalStateException se a entrega não estiver EM_TRANSITO
     */
    public void confirmarEntrega() {
        confirmarEntrega(LocalDate.now());
    }

    /**
     * Confirma que o cliente recebeu a encomenda numa data.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe a data de entrega.
     * </p>
     *
     * @param data a data em que foi entregue
     * @throws IllegalStateException    se a entrega não estiver EM_TRANSITO
     * @throws IllegalArgumentException se a data for nula
     */
    public void confirmarEntrega(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data é obrigatória.");
        }
        verificarEstado(EstadoEntrega.EM_TRANSITO);
        encomenda.mudarEstado(EstadoEncomenda.ENTREGUE);
        dataEntrega = data;
        estado = EstadoEntrega.ENTREGUE;
    }

    /**
     * Regista que a entrega foi devolvida (a encomenda continua ENVIADA
     * até se decidir o que fazer).
     *
     * @throws IllegalStateException se a entrega não estiver EM_TRANSITO
     */
    public void devolver() {
        verificarEstado(EstadoEntrega.EM_TRANSITO);
        estado = EstadoEntrega.DEVOLVIDA;
    }

    /**
     * Adia a data prevista.
     *
     * @param novaData a nova data prevista
     * @throws IllegalStateException    se a entrega já tiver terminado
     * @throws IllegalArgumentException se a data for nula
     */
    public void reagendar(LocalDate novaData) {
        if (novaData == null) {
            throw new IllegalArgumentException("A data é obrigatória.");
        }
        if (estado == EstadoEntrega.ENTREGUE || estado == EstadoEntrega.DEVOLVIDA) {
            throw new IllegalStateException("A entrega já terminou.");
        }
        dataPrevista = novaData;
    }

    /**
     * Verifica se a entrega está atrasada.
     *
     * @param hoje a data de referência
     * @return {@code true} se ainda não foi entregue e já passou a data prevista
     */
    public boolean estaAtrasada(LocalDate hoje) {
        return (estado == EstadoEntrega.PENDENTE || estado == EstadoEntrega.EM_TRANSITO)
                && hoje.isAfter(dataPrevista);
    }

    /**
     * Obtém a encomenda.
     *
     * @return a encomenda a entregar
     */
    public Encomenda getEncomenda() {
        return encomenda;
    }

    /**
     * Obtém a morada.
     *
     * @return a morada de entrega
     */
    public Morada getMorada() {
        return morada;
    }

    /**
     * Obtém a transportadora.
     *
     * @return o nome da transportadora
     */
    public String getTransportadora() {
        return transportadora;
    }

    /**
     * Obtém a data prevista.
     *
     * @return a data prevista de entrega
     */
    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    /**
     * Obtém a data de entrega.
     *
     * @return a data em que foi entregue, ou {@code null}
     */
    public LocalDate getDataEntrega() {
        return dataEntrega;
    }

    /**
     * Obtém o estado.
     *
     * @return o estado da entrega
     */
    public EstadoEntrega getEstado() {
        return estado;
    }

    /**
     * <b>OVERRIDING</b> - resumo da entrega.
     *
     * @return encomenda, estado, transportadora, data e morada
     */
    @Override
    public String toString() {
        return String.format("Entrega da encomenda #%d | %s | %s | prevista %s | %s",
                encomenda.getNumero(), estado, transportadora, dataPrevista, morada);
    }
}
