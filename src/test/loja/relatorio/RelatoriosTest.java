package loja.relatorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import loja.cliente.Cliente;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.relatorio.Relatorios.Entrada;
import loja.relatorio.Relatorios.Periodo;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link Relatorios}.
 * <p>
 * Dados: 4 encomendas pagas (e1 a e4), uma ainda criada e uma cancelada
 * (estas duas não contam). 30/11/2026 é segunda-feira, por isso 30/11 e
 * 01/12 estão na semana 49 e 08/12 na semana 50.
 * </p>
 */
class RelatoriosTest {

    private Cliente ana;
    private Cliente rui;
    private Encomenda e1;
    private Encomenda e2;
    private Encomenda e3;
    private Encomenda e4;
    private List<Encomenda> encomendas;
    private List<Produto> catalogo;
    private Relatorios relatorios;

    private Produto camisola(String codigo, double preco) {
        return new Camisola(codigo, "Básica", "Branco", "M", preco,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO));
    }

    @BeforeEach
    void preparar() {
        Produto p1 = camisola("CAM-1", 20.0);
        Produto p2 = camisola("CAM-2", 30.0);
        Produto p3 = camisola("CAM-3", 40.0);
        catalogo = List.of(p1, p2, p3);
        ana = new Cliente("Ana Costa", "123456789");
        rui = new Cliente("Rui Silva", "987654321");

        e1 = new Encomenda(1, ana, LocalDateTime.of(2026, 12, 1, 10, 0));
        e1.adicionarLinha(p1, 3);
        e1.adicionarLinha(p2, 1);
        e1.mudarEstado(EstadoEncomenda.PAGA);

        e2 = new Encomenda(2, rui, LocalDateTime.of(2026, 12, 1, 15, 0));
        e2.adicionarLinha(p1, 1);
        e2.mudarEstado(EstadoEncomenda.PAGA);

        e3 = new Encomenda(3, ana, LocalDateTime.of(2026, 12, 8, 9, 0));
        e3.adicionarLinha(p2, 2);
        e3.mudarEstado(EstadoEncomenda.PAGA);

        e4 = new Encomenda(4, null, LocalDateTime.of(2026, 11, 30, 18, 0));
        e4.adicionarLinha(p1, 1);
        e4.mudarEstado(EstadoEncomenda.PAGA);

        Encomenda criada = new Encomenda(5, ana, LocalDateTime.of(2026, 12, 2, 9, 0));
        criada.adicionarLinha(p3, 10);

        Encomenda cancelada = new Encomenda(6, ana, LocalDateTime.of(2026, 12, 2, 10, 0));
        cancelada.adicionarLinha(p2, 5);
        cancelada.mudarEstado(EstadoEncomenda.CANCELADA);

        encomendas = List.of(e1, e2, e3, e4, criada, cancelada);
        relatorios = new Relatorios(encomendas, catalogo);
    }

    @Test
    void produtosMaisVendidosOrdenaPorUnidades() {
        List<Entrada> lista = relatorios.produtosMaisVendidos();
        assertEquals(3, lista.size());
        assertEquals("CAM-1", lista.get(0).codigo());
        assertEquals(5, lista.get(0).quantidade());
        assertEquals("CAM-2", lista.get(1).codigo());
        assertEquals(3, lista.get(1).quantidade());
    }

    @Test
    void produtosMenosVendidosIncluiOsQueNuncaForamVendidos() {
        List<Entrada> lista = relatorios.produtosMenosVendidos(2);
        assertEquals(2, lista.size());
        assertEquals("CAM-3", lista.get(0).codigo());
        assertEquals(0, lista.get(0).quantidade());
        assertEquals("CAM-2", lista.get(1).codigo());
    }

    @Test
    void ignoraEncomendasCriadasECanceladas() {
        double esperado = e1.getTotal() + e2.getTotal() + e3.getTotal() + e4.getTotal();
        assertEquals(esperado, relatorios.faturacaoTotal(), 0.01);
        assertEquals(0, relatorios.produtosMaisVendidos().get(2).quantidade());
    }

    @Test
    void clientesOrdenadosPorVolumeSemConsumidorFinal() {
        List<Entrada> lista = relatorios.clientesPorVolume(10);
        assertEquals(2, lista.size());
        assertEquals("Ana Costa", lista.get(0).descricao());
        assertEquals(2, lista.get(0).quantidade());
        assertEquals(e1.getTotal() + e3.getTotal(), lista.get(0).valor(), 0.01);
        assertEquals("Rui Silva", lista.get(1).descricao());
    }

    @Test
    void faturacaoPorDia() {
        Map<String, Double> mapa = relatorios.faturacao(Periodo.DIA);
        assertEquals(3, mapa.size());
        assertEquals(e1.getTotal() + e2.getTotal(), mapa.get("2026-12-01"), 0.01);
        assertEquals(e4.getTotal(), mapa.get("2026-11-30"), 0.01);
    }

    @Test
    void faturacaoPorSemana() {
        Map<String, Double> mapa = relatorios.faturacao(Periodo.SEMANA);
        assertEquals(2, mapa.size());
        assertEquals(e1.getTotal() + e2.getTotal() + e4.getTotal(), mapa.get("2026-S49"), 0.01);
        assertEquals(e3.getTotal(), mapa.get("2026-S50"), 0.01);
    }

    @Test
    void faturacaoPorMes() {
        Map<String, Double> mapa = relatorios.faturacao(Periodo.MES);
        assertEquals(2, mapa.size());
        assertEquals(e4.getTotal(), mapa.get("2026-11"), 0.01);
        assertEquals(e1.getTotal() + e2.getTotal() + e3.getTotal(), mapa.get("2026-12"), 0.01);
    }

    @Test
    void limiteReduzOsResultados() {
        assertEquals(1, relatorios.produtosMaisVendidos(1).size());
        assertThrows(IllegalArgumentException.class, () -> relatorios.produtosMaisVendidos(0));
    }

    @Test
    void argumentosNulosLancamExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Relatorios(null, catalogo));
        assertThrows(IllegalArgumentException.class, () -> new Relatorios(encomendas, null));
        assertThrows(IllegalArgumentException.class, () -> relatorios.faturacao(null));
    }
}
