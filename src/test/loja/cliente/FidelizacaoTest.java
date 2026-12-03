package loja.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários de {@link NivelFidelizacao}, {@link Preferencias}
 * e dos pontos do {@link Cliente}.
 */
class FidelizacaoTest {

    /** Produto mínimo só para os testes. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(String cor, Categoria categoria) {
            super("T-1", "Teste", cor, "M", 10.0, categoria,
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

    private Cliente cliente;

    @BeforeEach
    void criarCliente() {
        cliente = new Cliente("Ana Costa", "123456789");
    }

    @Test
    void clienteNovoEBronze() {
        assertEquals(0, cliente.getPontos());
        assertEquals(NivelFidelizacao.BRONZE, cliente.getNivel());
    }

    @Test
    void nivelSobeComOsPontos() {
        cliente.adicionarPontos(500);
        assertEquals(NivelFidelizacao.PRATA, cliente.getNivel());
        cliente.adicionarPontos(1000);
        assertEquals(NivelFidelizacao.OURO, cliente.getNivel());
    }

    @Test
    void usarPontosDesceONivel() {
        cliente.adicionarPontos(600);
        cliente.usarPontos(200);
        assertEquals(400, cliente.getPontos());
        assertEquals(NivelFidelizacao.BRONZE, cliente.getNivel());
    }

    @Test
    void naoPodeUsarMaisPontosDoQueTem() {
        cliente.adicionarPontos(100);
        assertThrows(IllegalArgumentException.class, () -> cliente.usarPontos(101));
    }

    @Test
    void pontosNegativosLancamExcecao() {
        assertThrows(IllegalArgumentException.class, () -> cliente.adicionarPontos(-5));
    }

    @Test
    void preferenciasPorCategoriaOuCor() {
        Preferencias p = cliente.getPreferencias();
        p.adicionarCategoria(Categoria.MULHER);
        p.adicionarCor("Azul");

        assertTrue(p.gostaDe(new ProdutoTeste("Preto", Categoria.MULHER)));
        assertTrue(p.gostaDe(new ProdutoTeste("azul", Categoria.HOMEM)));
        assertFalse(p.gostaDe(new ProdutoTeste("Verde", Categoria.HOMEM)));
    }

    @Test
    void tamanhoHabitualFicaEmMaiusculas() {
        cliente.getPreferencias().setTamanhoHabitual("xl");
        assertEquals("XL", cliente.getPreferencias().getTamanhoHabitual());
    }
}
