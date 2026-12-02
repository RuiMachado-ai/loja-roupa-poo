package loja.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import loja.produto.Camisola;
import loja.produto.Casaco;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.produto.Vestido;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuProdutos}, simulando o que o utilizador escreve.
 */
class MenuProdutosTest {

    private final Colecao inverno = new Colecao("Inverno", 2026, Estacao.INVERNO);

    private final Colecao verao = new Colecao("Verão", 2026, Estacao.VERAO);

    /**
     * Cria uma consola que lê as linhas dadas, como se fossem escritas no teclado.
     *
     * @param linhas linhas que o "utilizador" escreve
     * @return a consola de teste
     */
    private Consola consolaCom(String... linhas) {
        return new Consola(new Scanner(String.join("\n", linhas) + "\n"));
    }

    /**
     * Cria uma lista com uma camisola e um vestido.
     *
     * @return a lista de produtos de exemplo
     */
    private List<Produto> exemplo() {
        List<Produto> produtos = new ArrayList<>();
        produtos.add(new Camisola("CAM-1", "Básica", "Branco", "M", 20.0, Categoria.UNISSEXO, inverno));
        produtos.add(new Vestido("VES-1", "Floral", "Verde", "S", 50.0, Categoria.MULHER, verao, true));
        return produtos;
    }

    @Test
    void registaUmaCamisola() {
        List<Produto> produtos = new ArrayList<>();
        new MenuProdutos(consolaCom("1", "1", "CAM-1", "Básica", "Branco", "M", "20",
                "4", "Inverno", "2026", "4", "0"), produtos).executar();
        assertEquals(1, produtos.size());
        assertEquals("Camisola", produtos.get(0).getTipo());
        assertEquals(25.00, produtos.get(0).calcularPrecoFinal(), 0.001);
    }

    @Test
    void registaUmCasacoImpermeavel() {
        List<Produto> produtos = new ArrayList<>();
        new MenuProdutos(consolaCom("1", "4", "CAS-1", "Parka", "Preto", "L", "100",
                "2", "Inverno", "2026", "4", "s", "0"), produtos).executar();
        assertEquals(1, produtos.size());
        Casaco casaco = (Casaco) produtos.get(0);
        assertEquals(true, casaco.isImpermeavel());
        assertEquals(129.15, casaco.calcularPrecoFinal(), 0.001);
    }

    @Test
    void tamanhoInvalidoNaoRegista() {
        List<Produto> produtos = new ArrayList<>();
        new MenuProdutos(consolaCom("1", "1", "CAM-1", "Básica", "Branco", "W", "20",
                "4", "Inverno", "2026", "4", "0"), produtos).executar();
        assertEquals(0, produtos.size());
    }

    @Test
    void codigoRepetidoNaoRegista() {
        List<Produto> produtos = exemplo();
        new MenuProdutos(consolaCom("1", "1", "cam-1", "0"), produtos).executar();
        assertEquals(2, produtos.size());
    }

    @Test
    void procuraPorCodigoSemDistinguirMaiusculas() {
        MenuProdutos menu = new MenuProdutos(consolaCom("0"), exemplo());
        assertNotNull(menu.procurarPorCodigo("cam-1"));
        assertNull(menu.procurarPorCodigo("XXX"));
    }

    @Test
    void filtraPorCategoriaColecaoEEstacao() {
        MenuProdutos menu = new MenuProdutos(consolaCom("0"), exemplo());
        assertEquals(1, menu.filtrarPorCategoria(Categoria.MULHER).size());
        assertEquals(0, menu.filtrarPorCategoria(Categoria.HOMEM).size());
        assertEquals(1, menu.filtrarPorColecao("verão").size());
        assertEquals("CAM-1", menu.filtrarPorEstacao(Estacao.INVERNO).get(0).getCodigo());
    }

    @Test
    void alteraOPreco() {
        List<Produto> produtos = exemplo();
        new MenuProdutos(consolaCom("7", "CAM-1", "30", "0"), produtos).executar();
        assertEquals(30.0, produtos.get(0).getPrecoBase(), 0.001);
    }
}
