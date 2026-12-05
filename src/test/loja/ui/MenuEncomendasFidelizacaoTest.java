package loja.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.stock.LojaFisica;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários dos pontos de fidelidade, do histórico de compras e do
 * acesso ao menu de entregas, no {@link MenuEncomendas}.
 */
class MenuEncomendasFidelizacaoTest {

    private DadosLoja dados;
    private Produto produto;
    private Cliente ana;
    private LojaFisica loja;

    @BeforeEach
    void preparar() {
        dados = new DadosLoja();
        produto = new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO));
        ana = new Cliente("Ana Costa", "123456789");
        loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        loja.adicionarStock(produto, 10);
        dados.getProdutos().add(produto);
        dados.getClientes().add(ana);
        dados.getLocais().add(loja);
    }

    /**
     * Corre o menu de encomendas e devolve o texto que ele escreveu no ecrã.
     *
     * @param linhas linhas que o "utilizador" escreve
     * @return o texto mostrado
     */
    private String correr(String... linhas) {
        Consola consola = new Consola(new Scanner(String.join("\n", linhas) + "\n"));
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            assertDoesNotThrow(() -> new MenuEncomendas(consola, dados).executar());
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private Encomenda encomenda(int numero, Cliente cliente) {
        Encomenda encomenda = new Encomenda(numero, cliente);
        encomenda.adicionarLinha(produto, 3);
        dados.getEncomendas().add(encomenda);
        return encomenda;
    }

    @Test
    void pagarDaPontosAoCliente() {
        Encomenda encomenda = encomenda(1, ana);
        correr("5", "1", "LOJA-1", "0");
        int esperado = (int) Math.floor(encomenda.getTotal());
        assertTrue(esperado > 0);
        assertEquals(esperado, ana.getPontos());
    }

    @Test
    void consumidorFinalNaoGanhaPontos() {
        encomenda(1, null);
        correr("5", "1", "LOJA-1", "0");
        assertEquals(0, ana.getPontos());
    }

    @Test
    void historicoMostraAsComprasEOTotalGasto() {
        Encomenda paga = encomenda(1, ana);
        paga.mudarEstado(EstadoEncomenda.PAGA);
        encomenda(2, ana);
        String texto = correr("7", "123456789", "0");
        assertTrue(texto.contains("Encomenda #1"));
        assertTrue(texto.contains("Encomenda #2"));
        assertTrue(texto.contains("Compras pagas: 1"));
    }

    @Test
    void historicoDeClienteSemComprasAvisa() {
        String texto = correr("7", "123456789", "0");
        assertTrue(texto.contains("Ainda não tem compras"));
    }

    @Test
    void historicoDeClienteInexistenteMostraErro() {
        String texto = correr("7", "000000000", "0");
        assertTrue(texto.contains("Cliente não encontrado"));
    }

    @Test
    void opcaoEntregasAbreOSubmenu() {
        String texto = correr("8", "0", "0");
        assertTrue(texto.contains("Planear entrega"));
    }
}
