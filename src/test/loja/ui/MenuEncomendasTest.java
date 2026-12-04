package loja.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import loja.venda.Fatura;
import loja.venda.Talao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuEncomendas}, simulando o que o utilizador escreve.
 */
class MenuEncomendasTest {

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
     * Corre o menu de encomendas com as linhas dadas, como se fossem escritas no teclado.
     *
     * @param linhas linhas que o "utilizador" escreve
     */
    private void correr(String... linhas) {
        Consola consola = new Consola(new Scanner(String.join("\n", linhas) + "\n"));
        new MenuEncomendas(consola, dados).executar();
    }

    /**
     * Cria uma encomenda com 3 unidades do produto e junta-a aos dados.
     *
     * @param cliente o cliente, ou {@code null} para consumidor final
     * @return a encomenda criada
     */
    private Encomenda encomendaCom3(Cliente cliente) {
        Encomenda encomenda = new Encomenda(1, cliente);
        encomenda.adicionarLinha(produto, 3);
        dados.getEncomendas().add(encomenda);
        return encomenda;
    }

    @Test
    void criaEncomendaDeConsumidorFinal() {
        correr("1", "", "CAM-1", "2", "", "0");
        assertEquals(1, dados.getEncomendas().size());
        Encomenda encomenda = dados.getEncomendas().get(0);
        assertEquals(1, encomenda.getNumero());
        assertNull(encomenda.getCliente());
        assertEquals(2, encomenda.getQuantidadeTotal());
    }

    @Test
    void naoCriaEncomendaParaClienteInexistente() {
        correr("1", "999999999", "0");
        assertEquals(0, dados.getEncomendas().size());
    }

    @Test
    void ignoraProdutoInexistenteEContinua() {
        correr("1", "123456789", "XXX", "CAM-1", "1", "", "0");
        Encomenda encomenda = dados.getEncomendas().get(0);
        assertEquals(ana, encomenda.getCliente());
        assertEquals(1, encomenda.getLinhas().size());
    }

    @Test
    void pagarRetiraOStockEEmiteTalaoParaConsumidorFinal() {
        Encomenda encomenda = encomendaCom3(null);
        correr("5", "1", "LOJA-1", "0");
        assertEquals(EstadoEncomenda.PAGA, encomenda.getEstado());
        assertEquals(7, loja.getQuantidade("CAM-1"));
        assertEquals(1, dados.getDocumentos().size());
        assertTrue(dados.getDocumentos().get(0) instanceof Talao);
    }

    @Test
    void pagarEncomendaComClienteEmiteFatura() {
        Encomenda encomenda = encomendaCom3(ana);
        correr("5", "1", "LOJA-1", "0");
        assertEquals(EstadoEncomenda.PAGA, encomenda.getEstado());
        assertTrue(dados.getDocumentos().get(0) instanceof Fatura);
    }

    @Test
    void pagarSemStockSuficienteNaoAlteraNada() {
        Encomenda encomenda = new Encomenda(1, null);
        encomenda.adicionarLinha(produto, 20);
        dados.getEncomendas().add(encomenda);
        correr("5", "1", "LOJA-1", "0");
        assertEquals(EstadoEncomenda.CRIADA, encomenda.getEstado());
        assertEquals(10, loja.getQuantidade("CAM-1"));
        assertEquals(0, dados.getDocumentos().size());
    }

    @Test
    void encomendaPagaAvancaParaEmPreparacao() {
        Encomenda encomenda = encomendaCom3(null);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        correr("6", "1", "1", "0");
        assertEquals(EstadoEncomenda.EM_PREPARACAO, encomenda.getEstado());
    }

    @Test
    void encomendaNovaPodeSerCancelada() {
        Encomenda encomenda = encomendaCom3(null);
        correr("6", "1", "1", "0");
        assertEquals(EstadoEncomenda.CANCELADA, encomenda.getEstado());
    }

    @Test
    void encomendaPagaNaoAceitaMaisProdutos() {
        Encomenda encomenda = encomendaCom3(null);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        correr("4", "1", "CAM-1", "1", "0");
        assertEquals(3, encomenda.getQuantidadeTotal());
    }
}
