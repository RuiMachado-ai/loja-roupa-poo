package loja.venda;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Documento emitido após uma venda paga.
 * <p>
 * <b>CLASSE ABSTRATA</b> - monta o texto comum (cabeçalho, linhas, total)
 * em {@link #gerarTexto()} e deixa às subclasses as partes que mudam:
 * a série ({@link #getSerie()}), o tipo ({@link #getTipoDocumento()}),
 * os dados do cliente ({@link #gerarDadosCliente()}) e o rodapé
 * ({@link #gerarRodape()}).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 * @see Fatura
 * @see Talao
 */
public abstract class Documento implements Imprimivel, Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Largura das linhas de separação. */
    private static final int LARGURA = 50;

    /** Formato da data de emissão. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Número sequencial dentro da série. */
    protected final int numero;

    /** Encomenda a que o documento se refere. */
    protected final Encomenda encomenda;

    /** Data e hora de emissão. */
    protected final LocalDateTime dataEmissao;

    /**
     * Cria um documento.
     *
     * @param numero      número sequencial (maior que zero)
     * @param encomenda   a encomenda, já paga
     * @param dataEmissao data e hora de emissão
     * @throws IllegalArgumentException se algum dado for inválido ou a encomenda não estiver paga
     */
    protected Documento(int numero, Encomenda encomenda, LocalDateTime dataEmissao) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número do documento tem de ser positivo.");
        }
        if (encomenda == null || dataEmissao == null) {
            throw new IllegalArgumentException("Encomenda e data são obrigatórias.");
        }
        if (!encomenda.getEstado().estaPaga()) {
            throw new IllegalArgumentException("Só se emitem documentos de encomendas pagas.");
        }
        this.numero = numero;
        this.encomenda = encomenda;
        this.dataEmissao = dataEmissao;
    }

    // ═══════════════════════ MÉTODOS ABSTRATOS ═══════════════════════

    /**
     * Obtém a série do documento (ex: "FT", "TL").
     * <p>
     * <b>MÉTODO ABSTRATO</b>.
     * </p>
     *
     * @return a série
     */
    public abstract String getSerie();

    /**
     * Obtém o tipo de documento (ex: "Fatura").
     * <p>
     * <b>MÉTODO ABSTRATO</b>.
     * </p>
     *
     * @return o nome do tipo de documento
     */
    public abstract String getTipoDocumento();

    /**
     * Gera o bloco com os dados do cliente.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - a fatura mostra nome, NIF e morada; o talão
     * pode não ter cliente.
     * </p>
     *
     * @return as linhas com os dados do cliente
     */
    protected abstract String gerarDadosCliente();

    // ═══════════════════════ TEXTO ═══════════════════════

    /**
     * Gera o rodapé do documento.
     * <p>
     * Versão padrão: só o agradecimento. As subclasses podem sobrepor
     * (<b>OVERRIDING</b>) e acrescentar informação.
     * </p>
     *
     * @return o texto do rodapé
     */
    protected String gerarRodape() {
        return "Obrigado pela preferência!";
    }

    /**
     * Monta o documento completo: cabeçalho, cliente, linhas, total e rodapé.
     *
     * @return o texto pronto a mostrar
     */
    @Override
    public String gerarTexto() {
        String dupla = "═".repeat(LARGURA);
        String simples = "─".repeat(LARGURA);
        StringBuilder sb = new StringBuilder();
        sb.append(dupla).append('\n');
        sb.append("LOJA DE VESTUÁRIO").append('\n');
        sb.append(getTipoDocumento()).append(' ').append(getNumeroDocumento()).append('\n');
        sb.append("Data: ").append(dataEmissao.format(FORMATO_DATA)).append('\n');
        sb.append(gerarDadosCliente()).append('\n');
        sb.append(simples).append('\n');
        for (LinhaEncomenda linha : encomenda.getLinhas()) {
            sb.append(linha).append('\n');
        }
        sb.append(simples).append('\n');
        sb.append(String.format("TOTAL: %.2f€", getTotal())).append('\n');
        sb.append(gerarRodape()).append('\n');
        sb.append(dupla);
        return sb.toString();
    }

    // ═══════════════════════ GETTERS ═══════════════════════

    /**
     * Obtém o número completo do documento (ex: "FT 2026/1").
     *
     * @return série, ano e número
     */
    public String getNumeroDocumento() {
        return String.format("%s %d/%d", getSerie(), dataEmissao.getYear(), numero);
    }

    /**
     * Obtém o número sequencial.
     *
     * @return o número dentro da série
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Obtém a encomenda.
     *
     * @return a encomenda do documento
     */
    public Encomenda getEncomenda() {
        return encomenda;
    }

    /**
     * Obtém a data de emissão.
     *
     * @return a data e hora de emissão
     */
    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    /**
     * Obtém o total (o da encomenda).
     *
     * @return o total em euros
     */
    public double getTotal() {
        return encomenda.getTotal();
    }

    /**
     * <b>OVERRIDING</b> - resumo numa linha (o texto completo está em
     * {@link #gerarTexto()}).
     *
     * @return tipo, número e total
     */
    @Override
    public String toString() {
        return String.format("%s %s | %.2f€", getTipoDocumento(), getNumeroDocumento(), getTotal());
    }
}
