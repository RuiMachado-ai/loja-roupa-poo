package loja.campanha;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Contrato de qualquer coisa que consegue dar desconto num produto.
 * <p>
 * <b>INTERFACE</b> - diz o que é preciso para calcular um desconto, sem
 * dizer como. A classe {@link Campanha} implementa-a e cada tipo de
 * campanha decide a quem e quanto desconta.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 * @see Campanha
 */
public interface Descontavel {

    /**
     * Calcula o desconto, em euros, para uma unidade de um produto.
     *
     * @param produto o produto a comprar
     * @param cliente o cliente que compra, ou {@code null} se não identificado
     * @return o valor do desconto em euros (0 se não se aplicar)
     */
    double calcularDesconto(Produto produto, Cliente cliente);

    /**
     * Calcula o preço final de uma unidade já com o desconto aplicado.
     * <p>
     * Método {@code default}: todas as classes que implementam a interface
     * recebem-no já feito.
     * </p>
     *
     * @param produto o produto a comprar
     * @param cliente o cliente que compra, ou {@code null}
     * @return o preço final com IVA menos o desconto, nunca negativo
     */
    default double calcularPrecoComDesconto(Produto produto, Cliente cliente) {
        double preco = produto.calcularPrecoFinal() - calcularDesconto(produto, cliente);
        return Math.max(0, Math.round(preco * 100.0) / 100.0);
    }
}
