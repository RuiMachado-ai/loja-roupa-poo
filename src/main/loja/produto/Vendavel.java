package loja.produto;

/**
 * Contrato de qualquer artigo que pode ser vendido na loja.
 * <p>
 * <b>INTERFACE</b> - define o que um artigo vendável tem de saber fazer,
 * sem dizer como. A classe {@link Produto} implementa-a e as subclasses
 * podem alterar o comportamento (overriding).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 * @see Produto
 */
public interface Vendavel {

    /** Taxa de IVA normal em Portugal (23%). */
    double IVA = 0.23;

    /**
     * Calcula o preço final de uma unidade, com IVA e taxas incluídas.
     *
     * @return o preço final unitário em euros
     */
    double calcularPrecoFinal();

    /**
     * Calcula o preço final de várias unidades.
     * <p>
     * <b>OVERLOADING</b> - mesmo nome de {@link #calcularPrecoFinal()},
     * mas recebe a quantidade. É um método {@code default}, por isso
     * todas as classes que implementam a interface o recebem já feito.
     * </p>
     *
     * @param quantidade número de unidades (maior que zero)
     * @return o preço final total em euros
     * @throws IllegalArgumentException se a quantidade não for positiva
     */
    default double calcularPrecoFinal(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade tem de ser positiva.");
        }
        return calcularPrecoFinal() * quantidade;
    }

    /**
     * Obtém a descrição do artigo para mostrar ao cliente e nas faturas.
     *
     * @return a descrição de venda
     */
    String obterDescricaoVenda();
}
