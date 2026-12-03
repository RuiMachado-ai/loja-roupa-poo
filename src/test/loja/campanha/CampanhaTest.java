package loja.campanha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import loja.cliente.Cliente;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários da classe abstrata {@link Campanha} e da interface
 * {@link Descontavel}, usando uma campanha mínima só para os testes.
 */
class CampanhaTest {

    /** Produto mínimo: preço base 10€, com IVA 12,30€. */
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

    /** Campanha de teste: 50% só para clientes identificados. */
    private static class CampanhaTeste extends Campanha {
        private static final long serialVersionUID = 1L;

        CampanhaTeste() {
            super("tst", "Teste", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        }

        @Override
        public boolean aplicaA(Produto produto, Cliente cliente) {
            return cliente != null;
        }

        @Override
        public double getPercentagem(Cliente cliente) {
            return 50;
        }

        @Override
        public String getDescricaoRegra() {
            return "50% para clientes";
        }
    }

    private final Campanha campanha = new CampanhaTeste();
    private final Produto produto = new ProdutoTeste();
    private final Cliente cliente = new Cliente("Ana", "123456789");

    @Test
    void codigoFicaEmMaiusculas() {
        assertEquals("TST", campanha.getCodigo());
    }

    @Test
    void ativaApenasDentroDoPeriodo() {
        assertTrue(campanha.estaAtiva(LocalDate.of(2026, 12, 1)));
        assertTrue(campanha.estaAtiva(LocalDate.of(2026, 12, 31)));
        assertFalse(campanha.estaAtiva(LocalDate.of(2026, 11, 30)));
        assertFalse(campanha.estaAtiva(LocalDate.of(2027, 1, 1)));
    }

    @Test
    void descontoQuandoSeAplica() {
        assertEquals(6.15, campanha.calcularDesconto(produto, cliente), 0.001);
        assertEquals(6.15, campanha.calcularPrecoComDesconto(produto, cliente), 0.001);
    }

    @Test
    void semDescontoQuandoNaoSeAplica() {
        assertEquals(0, campanha.calcularDesconto(produto, null), 0.001);
        assertEquals(12.30, campanha.calcularPrecoComDesconto(produto, null), 0.001);
    }

    @Test
    void fimAntesDoInicioLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Campanha("X", "X",
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean aplicaA(Produto p, Cliente c) {
                return true;
            }

            @Override
            public double getPercentagem(Cliente c) {
                return 10;
            }

            @Override
            public String getDescricaoRegra() {
                return "";
            }
        });
    }
}
