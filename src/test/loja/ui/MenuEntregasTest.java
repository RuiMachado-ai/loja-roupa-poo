package loja.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;
import loja.venda.EstadoEntrega;
import loja.venda.Entrega;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuEntregas}, simulando o que o utilizador escreve.
 * <p>
 * Encomendas de teste: #1 paga (Ana, com morada), #2 paga ao balcão (sem
 * cliente), #3 só criada (Ana) e #4 paga (Rui, sem morada).
 * </p>
 */
class MenuEntregasTest {

    private DadosLoja dados;
    private Cliente ana;
    private Encomenda paga;

    @BeforeEach
    void preparar() {
        dados = new DadosLoja();
        Produto produto = new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO));
        ana = new Cliente("Ana Costa", "123456789");
        ana.adicionarMorada("Rua A, 1", "6200-001", "Covilhã");
        Cliente rui = new Cliente("Rui Silva", "987654321");

        paga = new Encomenda(1, ana);
        paga.adicionarLinha(produto, 1);
        paga.mudarEstado(EstadoEncomenda.PAGA);

        Encomenda balcao = new Encomenda(2, null);
        balcao.adicionarLinha(produto, 1);
        balcao.mudarEstado(EstadoEncomenda.PAGA);

        Encomenda aberta = new Encomenda(3, ana);
        aberta.adicionarLinha(produto, 1);

        Encomenda semMorada = new Encomenda(4, rui);
        semMorada.adicionarLinha(produto, 1);
        semMorada.mudarEstado(EstadoEncomenda.PAGA);

        dados.getClientes().add(ana);
        dados.getEncomendas().add(paga);
        dados.getEncomendas().add(balcao);
        dados.getEncomendas().add(aberta);
        dados.getEncomendas().add(semMorada);
    }

    /**
     * Corre o menu de entregas e devolve o texto que ele escreveu no ecrã.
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
            assertDoesNotThrow(() -> new MenuEntregas(consola, dados).executar());
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private Entrega entregaPlaneada() {
        Entrega entrega = new Entrega(paga, ana.getMoradaPrincipal(), "CTT", LocalDate.now().plusDays(3));
        dados.getEntregas().add(entrega);
        return entrega;
    }

    @Test
    void planeiaEntregaDeEncomendaPagaComCliente() {
        correr("1", "1", "1", "CTT", "5", "0");
        assertEquals(1, dados.getEntregas().size());
        Entrega entrega = dados.getEntregas().get(0);
        assertEquals(EstadoEntrega.PENDENTE, entrega.getEstado());
        assertEquals("CTT", entrega.getTransportadora());
        assertEquals(LocalDate.now().plusDays(5), entrega.getDataPrevista());
    }

    @Test
    void naoPlaneiaEntregaParaConsumidorFinal() {
        correr("1", "2", "0");
        assertEquals(0, dados.getEntregas().size());
    }

    @Test
    void naoPlaneiaEntregaDeEncomendaPorPagar() {
        correr("1", "3", "0");
        assertEquals(0, dados.getEntregas().size());
    }

    @Test
    void naoPlaneiaDuasEntregasParaAMesmaEncomenda() {
        entregaPlaneada();
        correr("1", "1", "0");
        assertEquals(1, dados.getEntregas().size());
    }

    @Test
    void clienteSemMoradaNaoTemEntrega() {
        String texto = correr("1", "4", "0");
        assertEquals(0, dados.getEntregas().size());
        assertTrue(texto.contains("não tem moradas"));
    }

    @Test
    void expedirEConfirmarAtualizamAEncomenda() {
        Entrega entrega = entregaPlaneada();
        correr("3", "1", "4", "1", "0");
        assertEquals(EstadoEntrega.ENTREGUE, entrega.getEstado());
        assertEquals(EstadoEncomenda.ENTREGUE, paga.getEstado());
    }

    @Test
    void naoConfirmaEntregaQueNaoFoiExpedida() {
        Entrega entrega = entregaPlaneada();
        correr("4", "1", "0");
        assertEquals(EstadoEntrega.PENDENTE, entrega.getEstado());
    }

    @Test
    void registaDevolucao() {
        Entrega entrega = entregaPlaneada();
        correr("3", "1", "5", "1", "0");
        assertEquals(EstadoEntrega.DEVOLVIDA, entrega.getEstado());
    }

    @Test
    void reagendaAEntrega() {
        Entrega entrega = entregaPlaneada();
        correr("6", "1", "10", "0");
        assertEquals(LocalDate.now().plusDays(10), entrega.getDataPrevista());
    }

    @Test
    void listarSemEntregasAvisa() {
        String texto = correr("2", "0");
        assertTrue(texto.contains("Ainda não há entregas"));
    }
}
