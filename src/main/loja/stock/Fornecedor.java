package loja.stock;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import loja.cliente.Pessoa;
import loja.produto.Produto;

/**
 * Fornecedor de roupa (empresa a quem a loja encomenda produtos).
 * <p>
 * <b>HERANÇA</b> - estende {@link Pessoa}, reaproveitando nome, NIF
 * (NIPC da empresa), email e telefone. Acrescenta o prazo de entrega e
 * a lista de produtos que fornece.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class Fornecedor extends Pessoa {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Dias que o fornecedor demora a entregar. */
    private final int prazoEntregaDias;

    /** Códigos dos produtos fornecidos (ordenados). */
    private final Set<String> codigosProdutos = new TreeSet<>();

    /**
     * Cria um fornecedor.
     *
     * @param nome             nome da empresa
     * @param nif              NIPC com 9 dígitos
     * @param email            email de encomendas
     * @param prazoEntregaDias dias até entregar (maior que zero)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Fornecedor(String nome, String nif, String email, int prazoEntregaDias) {
        super(nome, nif, email, null);
        if (prazoEntregaDias <= 0) {
            throw new IllegalArgumentException("O prazo de entrega tem de ser positivo.");
        }
        this.prazoEntregaDias = prazoEntregaDias;
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Pessoa}.
     *
     * @return "Fornecedor"
     */
    @Override
    public String getTipo() {
        return "Fornecedor";
    }

    /**
     * Regista um produto fornecido por este fornecedor.
     * <p>
     * <b>OVERLOADING 1/2</b> - recebe o código.
     * </p>
     *
     * @param codigoProduto o código do produto
     * @throws IllegalArgumentException se o código for vazio
     */
    public void adicionarProduto(String codigoProduto) {
        if (codigoProduto == null || codigoProduto.isBlank()) {
            throw new IllegalArgumentException("O código do produto é obrigatório.");
        }
        codigosProdutos.add(codigoProduto.trim().toUpperCase());
    }

    /**
     * Regista um produto fornecido por este fornecedor.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o objeto {@link Produto}.
     * </p>
     *
     * @param produto o produto
     */
    public void adicionarProduto(Produto produto) {
        adicionarProduto(produto.getCodigo());
    }

    /**
     * Verifica se fornece um produto.
     *
     * @param codigoProduto o código do produto
     * @return {@code true} se o fornecer
     */
    public boolean fornece(String codigoProduto) {
        return codigoProduto != null && codigosProdutos.contains(codigoProduto.trim().toUpperCase());
    }

    /**
     * Obtém os produtos fornecidos (só leitura).
     *
     * @return conjunto não modificável de códigos
     */
    public Set<String> getCodigosProdutos() {
        return Collections.unmodifiableSet(codigosProdutos);
    }

    /**
     * Obtém o prazo de entrega.
     *
     * @return os dias até entregar
     */
    public int getPrazoEntregaDias() {
        return prazoEntregaDias;
    }

    /**
     * <b>OVERRIDING</b> - acrescenta o prazo e o número de produtos.
     *
     * @return resumo do fornecedor
     */
    @Override
    public String toString() {
        return super.toString() + String.format(" | prazo %d dia(s) | %d produto(s)",
                prazoEntregaDias, codigosProdutos.size());
    }
}
