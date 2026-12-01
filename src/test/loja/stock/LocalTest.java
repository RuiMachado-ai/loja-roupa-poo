package loja.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários de {@link Local}, {@link Armazem}, {@link LojaFisica}
 * e {@link LojaOnline}.
 */
class LocalTest {

    /** Produto mínimo só para os testes. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(String codigo) {
            super(codigo, "Teste", "Preto", "M", 10.0, Categoria.UNISSEXO,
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

    private final Produto produto = new ProdutoTeste("CAM-1");

    @Test
    void adicionarERemoverStock() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        loja.adicionarStock(produto, 10);
        loja.adicionarStock("cam-1", 5);
        loja.removerStock("CAM-1", 3);
        assertEquals(12, loja.getQuantidade(produto));
        assertEquals(12, loja.getQuantidade("cam-1"));
    }

    @Test
    void naoPodeRemoverMaisDoQueTem() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        loja.adicionarStock(produto, 2);
        assertThrows(IllegalStateException.class, () -> loja.removerStock("CAM-1", 3));
        assertEquals(2, loja.getQuantidade(produto));
    }

    @Test
    void produtoSemStockTemZero() {
        assertEquals(0, new LojaOnline("WEB", "Online", "www.loja.pt").getQuantidade("X"));
    }

    @Test
    void armazemRespeitaACapacidade() {
        Armazem a = new Armazem("ARM-1", "Central", 100);
        a.adicionarStock(produto, 90);
        assertThrows(IllegalStateException.class, () -> a.adicionarStock(produto, 11));
        assertEquals(10, a.getEspacoLivre());
    }

    @Test
    void cadaTipoTemOSeuMinimoPadrao() {
        assertEquals(20, new Armazem("A", "A", 1000).getStockMinimo("X"));
        assertEquals(5, new LojaFisica("B", "B", "Covilhã").getStockMinimo("X"));
        assertEquals(10, new LojaOnline("C", "C", "www.c.pt").getStockMinimo("X"));
    }

    @Test
    void ruturaComMinimoDefinido() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        loja.adicionarStock(produto, 3);
        assertTrue(loja.estaEmRutura("CAM-1"));
        loja.definirStockMinimo("CAM-1", 2);
        assertFalse(loja.estaEmRutura("CAM-1"));
    }

    @Test
    void soAsLojasVendemAoPublico() {
        List<Local> locais = List.of(new Armazem("A", "A", 10),
                new LojaFisica("B", "B", "Covilhã"), new LojaOnline("C", "C", "www.c.pt"));
        int vendem = 0;
        for (Local l : locais) {
            if (l.vendeAoPublico()) {
                vendem++;
            }
        }
        assertEquals(2, vendem);
    }

    @Test
    void quantidadeNegativaLancaExcecao() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        assertThrows(IllegalArgumentException.class, () -> loja.adicionarStock(produto, -1));
    }
}
