package loja.persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Conjunto de todos os dados da loja que ficam guardados em ficheiro.
 * <p>
 * É um único objeto {@link Serializable}, por isso o {@link Repositorio}
 * guarda e carrega tudo de uma só vez. Quando houver mais dados para
 * guardar (encomendas, locais de stock...), acrescentam-se aqui as listas.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Repositorio
 */
public class DadosLoja implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Clientes registados. */
    private final List<Cliente> clientes = new ArrayList<>();

    /** Produtos do catálogo. */
    private final List<Produto> produtos = new ArrayList<>();

    /**
     * Obtém a lista de clientes (pode ser alterada diretamente).
     *
     * @return a lista de clientes
     */
    public List<Cliente> getClientes() {
        return clientes;
    }

    /**
     * Obtém a lista de produtos (pode ser alterada diretamente).
     *
     * @return a lista de produtos
     */
    public List<Produto> getProdutos() {
        return produtos;
    }

    /**
     * Indica se ainda não há nenhum dado registado.
     *
     * @return {@code true} se não houver clientes nem produtos
     */
    public boolean estaVazio() {
        return clientes.isEmpty() && produtos.isEmpty();
    }

    /**
     * <b>OVERRIDING</b> - resumo do que está guardado.
     *
     * @return o número de clientes e de produtos
     */
    @Override
    public String toString() {
        return String.format("%d clientes, %d produtos", clientes.size(), produtos.size());
    }
}
