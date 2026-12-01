package loja.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários de {@link Fornecedor} e {@link AlertaRutura}.
 */
class FornecedorRuturaTest {

    @Test
    void fornecedorRegistaProdutos() {
        Fornecedor f = new Fornecedor("Têxteis Beira", "500100200", "encomendas@tb.pt", 7);
        f.adicionarProduto("cam-1");
        assertTrue(f.fornece("CAM-1"));
        assertFalse(f.fornece("CAL-1"));
        assertEquals("Fornecedor", f.getTipo());
    }

    @Test
    void prazoInvalidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("X", "500100200", null, 0));
    }

    @Test
    void nifDoFornecedorEValidadoPelaPessoa() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fornecedor("X", "123", null, 5));
    }

    @Test
    void alertaSoParaProdutosAbaixoDoMinimo() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        loja.adicionarStock("CAM-1", 2);
        loja.adicionarStock("CAL-1", 10);

        List<AlertaRutura> alertas = AlertaRutura.verificar(loja);

        assertEquals(1, alertas.size());
        AlertaRutura a = alertas.get(0);
        assertEquals("CAM-1", a.getCodigoProduto());
        assertEquals(3, a.getQuantidadeEmFalta());
        assertEquals(8, a.getQuantidadeSugerida());
    }

    @Test
    void semAlertasQuandoEstaTudoBem() {
        Local loja = new LojaFisica("LJ-1", "Loja Centro", "Covilhã");
        loja.adicionarStock("CAM-1", 5);
        assertTrue(AlertaRutura.verificar(loja).isEmpty());
    }
}
