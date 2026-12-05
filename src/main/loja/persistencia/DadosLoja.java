package loja.persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import loja.cliente.Cliente;
import loja.produto.Produto;
import loja.stock.Local;
import loja.venda.Documento;
import loja.venda.Encomenda;
import loja.venda.Entrega;

/**
 * Conjunto de todos os dados da loja que ficam guardados em ficheiro.
 * <p>
 * É um único objeto {@link Serializable}, por isso o {@link Repositorio}
 * guarda e carrega tudo de uma só vez. Tem também as pesquisas mais usadas
 * pelos menus (produto por código, cliente por NIF...) e a numeração
 * sequencial de encomendas e documentos.
 * </p>
 *
 * @author Rui Machado
 * @version 2.1
 * @since 2026
 * @see Repositorio
 */
public class DadosLoja implements Serializable {

    /** Identificador de versão para serialização (3: acrescentou as entregas). */
    private static final long serialVersionUID = 3L;

    /** Clientes registados. */
    private final List<Cliente> clientes = new ArrayList<>();

    /** Produtos do catálogo. */
    private final List<Produto> produtos = new ArrayList<>();

    /** Locais com stock (armazéns e lojas). */
    private final List<Local> locais = new ArrayList<>();

    /** Encomendas e vendas. */
    private final List<Encomenda> encomendas = new ArrayList<>();

    /** Faturas e talões emitidos. */
    private final List<Documento> documentos = new ArrayList<>();

    /** Entregas ao domicílio. */
    private final List<Entrega> entregas = new ArrayList<>();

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
     * Obtém a lista de locais de stock (pode ser alterada diretamente).
     *
     * @return a lista de locais
     */
    public List<Local> getLocais() {
        return locais;
    }

    /**
     * Obtém a lista de encomendas (pode ser alterada diretamente).
     *
     * @return a lista de encomendas
     */
    public List<Encomenda> getEncomendas() {
        return encomendas;
    }

    /**
     * Obtém a lista de documentos emitidos (pode ser alterada diretamente).
     *
     * @return a lista de faturas e talões
     */
    public List<Documento> getDocumentos() {
        return documentos;
    }

    /**
     * Obtém a lista de entregas (pode ser alterada diretamente).
     *
     * @return a lista de entregas
     */
    public List<Entrega> getEntregas() {
        return entregas;
    }

    /**
     * Procura um produto pelo código.
     *
     * @param codigo o código (não distingue maiúsculas)
     * @return o produto, ou {@code null} se não existir
     */
    public Produto procurarProduto(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Produto p : produtos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Procura um cliente pelo NIF.
     *
     * @param nif o NIF
     * @return o cliente, ou {@code null} se não existir
     */
    public Cliente procurarCliente(String nif) {
        if (nif == null) {
            return null;
        }
        for (Cliente c : clientes) {
            if (c.getNif().equals(nif.trim())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Procura um local de stock pelo código.
     *
     * @param codigo o código (não distingue maiúsculas)
     * @return o local, ou {@code null} se não existir
     */
    public Local procurarLocal(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Local l : locais) {
            if (l.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return l;
            }
        }
        return null;
    }

    /**
     * Procura uma encomenda pelo número.
     *
     * @param numero o número da encomenda
     * @return a encomenda, ou {@code null} se não existir
     */
    public Encomenda procurarEncomenda(int numero) {
        for (Encomenda e : encomendas) {
            if (e.getNumero() == numero) {
                return e;
            }
        }
        return null;
    }

    /**
     * Procura a entrega de uma encomenda.
     *
     * @param numeroEncomenda o número da encomenda
     * @return a entrega, ou {@code null} se a encomenda não tiver entrega planeada
     */
    public Entrega procurarEntrega(int numeroEncomenda) {
        for (Entrega e : entregas) {
            if (e.getEncomenda().getNumero() == numeroEncomenda) {
                return e;
            }
        }
        return null;
    }

    /**
     * Calcula o número da próxima encomenda.
     *
     * @return o maior número existente mais um (1 se não houver encomendas)
     */
    public int proximoNumeroEncomenda() {
        int maior = 0;
        for (Encomenda e : encomendas) {
            maior = Math.max(maior, e.getNumero());
        }
        return maior + 1;
    }

    /**
     * Calcula o número do próximo documento de uma série.
     *
     * @param serie a série (ex: "FT" ou "TL")
     * @return o maior número existente nessa série mais um
     */
    public int proximoNumeroDocumento(String serie) {
        int maior = 0;
        for (Documento d : documentos) {
            if (d.getSerie().equals(serie)) {
                maior = Math.max(maior, d.getNumero());
            }
        }
        return maior + 1;
    }

    /**
     * Indica se ainda não há nenhum dado registado.
     *
     * @return {@code true} se todas as listas estiverem vazias
     */
    public boolean estaVazio() {
        return clientes.isEmpty() && produtos.isEmpty() && locais.isEmpty()
                && encomendas.isEmpty() && documentos.isEmpty() && entregas.isEmpty();
    }

    /**
     * <b>OVERRIDING</b> - resumo do que está guardado.
     *
     * @return o número de clientes, produtos, locais, encomendas e entregas
     */
    @Override
    public String toString() {
        return String.format("%d clientes, %d produtos, %d locais, %d encomendas, %d entregas",
                clientes.size(), produtos.size(), locais.size(), encomendas.size(), entregas.size());
    }
}
