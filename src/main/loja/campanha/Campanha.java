package loja.campanha;

import java.io.Serializable;
import java.time.LocalDate;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Campanha de descontos com período de validade.
 * <p>
 * <b>CLASSE ABSTRATA</b> - guarda o que é comum a todas as campanhas
 * (código, nome, datas) e implementa {@link Descontavel}. Cada subclasse
 * diz <i>a quem</i> se aplica ({@link #aplicaA}) e <i>quanto</i> desconta
 * ({@link #getPercentagem}).
 * </p>
 * <p>
 * O desconto é calculado na altura da venda e <b>não altera o preço do
 * produto</b> (no trabalho antigo o desconto mudava o preço para sempre).
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 * @see Descontavel
 */
public abstract class Campanha implements Descontavel, Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Código único da campanha (ex: "VERAO26"). */
    protected final String codigo;

    /** Nome da campanha. */
    protected final String nome;

    /** Primeiro dia da campanha. */
    protected final LocalDate dataInicio;

    /** Último dia da campanha (inclusive). */
    protected final LocalDate dataFim;

    /**
     * Cria uma campanha.
     *
     * @param codigo     código único (obrigatório)
     * @param nome       nome da campanha (obrigatório)
     * @param dataInicio primeiro dia
     * @param dataFim    último dia (igual ou depois do início)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    protected Campanha(String codigo, String nome, LocalDate dataInicio, LocalDate dataFim) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código da campanha é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da campanha é obrigatório.");
        }
        if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
            throw new IllegalArgumentException("Datas da campanha inválidas.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    /**
     * Valida uma percentagem de desconto (para usar nas subclasses).
     *
     * @param percentagem a percentagem a validar
     * @return a mesma percentagem, se for válida
     * @throws IllegalArgumentException se não estiver entre 0 (exclusive) e 100
     */
    protected static double validarPercentagem(double percentagem) {
        if (percentagem <= 0 || percentagem > 100) {
            throw new IllegalArgumentException("A percentagem tem de estar entre 0 e 100.");
        }
        return percentagem;
    }

    // ═══════════════════════ MÉTODOS ABSTRATOS ═══════════════════════

    /**
     * Verifica se a campanha se aplica a este produto e cliente.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - cada tipo de campanha tem a sua regra.
     * </p>
     *
     * @param produto o produto a comprar
     * @param cliente o cliente, ou {@code null} se não identificado
     * @return {@code true} se a campanha dá desconto nesta compra
     */
    public abstract boolean aplicaA(Produto produto, Cliente cliente);

    /**
     * Obtém a percentagem de desconto para este cliente.
     * <p>
     * <b>MÉTODO ABSTRATO</b> - só é chamado quando {@link #aplicaA} é verdadeiro.
     * </p>
     *
     * @param cliente o cliente, ou {@code null}
     * @return a percentagem de desconto (0-100)
     */
    public abstract double getPercentagem(Cliente cliente);

    /**
     * Obtém a descrição da regra da campanha (ex: "20% em Mulher").
     * <p>
     * <b>MÉTODO ABSTRATO</b>.
     * </p>
     *
     * @return a descrição da regra
     */
    public abstract String getDescricaoRegra();

    // ═══════════════════════ DESCONTAVEL ═══════════════════════

    /**
     * Calcula o desconto em euros sobre o preço final (com IVA).
     * <p>
     * Não verifica as datas: quem gere as campanhas só deve usar as que
     * {@link #estaAtiva()}.
     * </p>
     *
     * @param produto o produto a comprar
     * @param cliente o cliente, ou {@code null}
     * @return o desconto em euros, arredondado ao cêntimo (0 se não se aplicar)
     */
    @Override
    public double calcularDesconto(Produto produto, Cliente cliente) {
        if (produto == null || !aplicaA(produto, cliente)) {
            return 0;
        }
        double desconto = produto.calcularPrecoFinal() * getPercentagem(cliente) / 100;
        return Math.round(desconto * 100.0) / 100.0;
    }

    // ═══════════════════════ DATAS ═══════════════════════

    /**
     * Verifica se a campanha está ativa hoje.
     * <p>
     * <b>OVERLOADING 1/2</b> - usa a data de hoje.
     * </p>
     *
     * @return {@code true} se hoje está dentro do período
     */
    public boolean estaAtiva() {
        return estaAtiva(LocalDate.now());
    }

    /**
     * Verifica se a campanha está ativa numa data.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe a data a verificar.
     * </p>
     *
     * @param data a data a verificar
     * @return {@code true} se a data está entre o início e o fim (inclusive)
     */
    public boolean estaAtiva(LocalDate data) {
        return !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    // ═══════════════════════ GETTERS ═══════════════════════

    /**
     * Obtém o código.
     *
     * @return o código da campanha, em maiúsculas
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtém o nome.
     *
     * @return o nome da campanha
     */
    public String getNome() {
        return nome;
    }

    /**
     * Obtém a data de início.
     *
     * @return o primeiro dia da campanha
     */
    public LocalDate getDataInicio() {
        return dataInicio;
    }

    /**
     * Obtém a data de fim.
     *
     * @return o último dia da campanha
     */
    public LocalDate getDataFim() {
        return dataFim;
    }

    /**
     * <b>OVERRIDING</b> - resumo da campanha.
     *
     * @return código, nome, regra e período
     */
    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%s a %s)",
                codigo, nome, getDescricaoRegra(), dataInicio, dataFim);
    }
}
