package loja.venda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import loja.cliente.Cliente;
import loja.cliente.Morada;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários de {@link Entrega}.
 */
class EntregaTest {

    /** Produto mínimo só para os testes. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste() {
            super("T-1", "Teste", "Preto", "M", 10.0, Categoria.UNISSEXO,
                    new Colecao("Teste", 2026, Estacao.TODO_O_ANO));
        }

        @Override
        public String getTipo() {
            return "Teste";
        }

        @Override
        public String[] getTamanhosPermitidos() {
            return new String[] {"M"};
        }
    }

    private static final LocalDate PREVISTA = LocalDate.of(2026, 12, 10);
    private final Morada morada = new Morada("Rua A, 1", "6200-001", "Covilhã");

    private Encomenda encomenda;

    @BeforeEach
    void criarEncomendaPaga() {
        encomenda = new Encomenda(1, new Cliente("Ana", "123456789"));
        encomenda.adicionarLinha(new ProdutoTeste(), 1);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
    }

    @Test
    void naoPodeEnviarEncomendaPorPagar() {
        Encomenda porPagar = new Encomenda(2, null);
        assertThrows(IllegalArgumentException.class,
                () -> new Entrega(porPagar, morada, "CTT", PREVISTA));
    }

    @Test
    void expedirMudaTambemAEncomenda() {
        Entrega e = new Entrega(encomenda, morada, "CTT", PREVISTA);
        e.expedir();
        assertEquals(EstadoEntrega.EM_TRANSITO, e.getEstado());
        assertEquals(EstadoEncomenda.ENVIADA, encomenda.getEstado());
    }

    @Test
    void confirmarEntregaComData() {
        Entrega e = new Entrega(encomenda, morada, "CTT", PREVISTA);
        e.expedir();
        e.confirmarEntrega(LocalDate.of(2026, 12, 9));
        assertEquals(EstadoEntrega.ENTREGUE, e.getEstado());
        assertEquals(EstadoEncomenda.ENTREGUE, encomenda.getEstado());
        assertEquals(LocalDate.of(2026, 12, 9), e.getDataEntrega());
    }

    @Test
    void naoPodeConfirmarSemExpedir() {
        Entrega e = new Entrega(encomenda, morada, "CTT", PREVISTA);
        assertThrows(IllegalStateException.class, e::confirmarEntrega);
    }

    @Test
    void atrasada() {
        Entrega e = new Entrega(encomenda, morada, "CTT", PREVISTA);
        assertFalse(e.estaAtrasada(PREVISTA));
        assertTrue(e.estaAtrasada(PREVISTA.plusDays(1)));
        e.reagendar(PREVISTA.plusDays(5));
        assertFalse(e.estaAtrasada(PREVISTA.plusDays(1)));
    }

    @Test
    void devolvida() {
        Entrega e = new Entrega(encomenda, morada, "CTT", PREVISTA);
        e.expedir();
        e.devolver();
        assertEquals(EstadoEntrega.DEVOLVIDA, e.getEstado());
        assertThrows(IllegalStateException.class, () -> e.reagendar(PREVISTA));
    }
}
