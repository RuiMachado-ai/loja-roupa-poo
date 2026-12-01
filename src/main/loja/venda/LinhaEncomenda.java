package loja.venda;

import java.io.Serializable;

import loja.produto.Produto;

/**
 * Uma linha de uma encomenda: um produto, a quantidade e o preço.
 * <p>
 * O preço unitário é <b>copiado</b> do produto no momento da venda, para
 * que faturas antigas não mudem se o preço do produto mudar depois.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class LinhaEncomenda implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Produto vendido. */
    private final Produto produto;

    /** Quantidade vendida. */
    private int quantidade;

    /** Preço unitário com IVA no momento da venda. */
    private final double precoUnitario;

    /** Desconto por unidade, em euros (das campanhas). */
    private double descontoUnitario;

    /**
     * Cria uma linha com o preço atual do produto.
     *
     * @param produto    o produto vendido
     * @param quantidade a quantidade (maior que zero)
     * @throws IllegalArgumentException se o produto for nulo ou a quantidade inválida
     */
    public LinhaEncomenda(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto é obrigatório.");
        }
        validarQuantidade(quantidade);
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.calcularPrecoFinal();
    }

    /**
     * Valida uma quantidade.
     *
     * @param quantidade a quantidade
     * @throws IllegalArgumentException se não for positiva
     */
    private static void validarQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade tem de ser positiva.");
        }
    }

    /**
     * Soma unidades a esta linha (quando o mesmo produto é adicionado outra vez).
     *
     * @param mais unidades a somar (maior que zero)
     * @throws IllegalArgumentException se não for positiva
     */
    public void adicionarQuantidade(int mais) {
        validarQuantidade(mais);
        quantidade += mais;
    }

    /**
     * Define o desconto por unidade.
     *
     * @param desconto o desconto em euros (entre 0 e o preço unitário)
     * @throws IllegalArgumentException se estiver fora do intervalo
     */
    public void setDescontoUnitario(double desconto) {
        if (desconto < 0 || desconto > precoUnitario) {
            throw new IllegalArgumentException("Desconto inválido: " + desconto);
        }
        this.descontoUnitario = desconto;
    }

    /**
     * Obtém o produto.
     *
     * @return o produto vendido
     */
    public Produto getProduto() {
        return produto;
    }

    /**
     * Obtém a quantidade.
     *
     * @return a quantidade vendida
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Obtém o preço unitário (com IVA, antes do desconto).
     *
     * @return o preço unitário em euros
     */
    public double getPrecoUnitario() {
        return precoUnitario;
    }

    /**
     * Obtém o desconto por unidade.
     *
     * @return o desconto unitário em euros
     */
    public double getDescontoUnitario() {
        return descontoUnitario;
    }

    /**
     * Calcula o subtotal da linha: (preço - desconto) × quantidade.
     *
     * @return o subtotal em euros, arredondado ao cêntimo
     */
    public double getSubtotal() {
        return Math.round((precoUnitario - descontoUnitario) * quantidade * 100.0) / 100.0;
    }

    /**
     * <b>OVERRIDING</b> - linha formatada para listagens e faturas.
     *
     * @return quantidade, descrição, preço unitário e subtotal
     */
    @Override
    public String toString() {
        String desconto = descontoUnitario > 0
                ? String.format(" (-%.2f€)", descontoUnitario) : "";
        return String.format("%d x %s @ %.2f€%s = %.2f€", quantidade,
                produto.obterDescricaoVenda(), precoUnitario, desconto, getSubtotal());
    }
}
