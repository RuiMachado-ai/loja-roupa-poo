package loja.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários das subclasses de {@link Produto}.
 */
class TiposProdutoTest {

    private final Colecao colecao = new Colecao("Inverno", 2026, Estacao.INVERNO);

    @Test
    void camisolaTemTaxaDeSustentabilidade() {
        Produto c = new Camisola("CAM-1", "Básica", "Branco", "m", 100.0,
                Categoria.UNISSEXO, colecao);
        assertEquals(125.00, c.calcularPrecoFinal(), 0.001);
        assertEquals("Camisola", c.getTipo());
    }

    @Test
    void calcaUsaTamanhosNumericos() {
        assertThrows(IllegalArgumentException.class, () -> new Calca("CAL-1", "Jeans",
                "Azul", "M", 40.0, Categoria.HOMEM, colecao));
        Calca c = new Calca("CAL-1", "Jeans", "Azul", "40", 40.0, Categoria.HOMEM, colecao);
        assertEquals(49.20, c.calcularPrecoFinal(), 0.001);
    }

    @Test
    void calcaSemCorteFicaRegular() {
        Calca c = new Calca("CAL-1", "Jeans", "Azul", "40", 40.0, Categoria.HOMEM, colecao);
        assertEquals("Regular", c.getCorte());
        Calca slim = new Calca("CAL-2", "Jeans", "Azul", "40", 40.0, Categoria.HOMEM,
                colecao, "Slim");
        assertEquals("Calça Jeans Azul, corte Slim (Tamanho: 40)", slim.obterDescricaoVenda());
    }

    @Test
    void vestidoNaoTemXXL() {
        assertThrows(IllegalArgumentException.class, () -> new Vestido("VES-1", "Floral",
                "Verde", "XXL", 50.0, Categoria.MULHER, colecao, true));
    }

    @Test
    void vestidoDizSeECompridoOuCurto() {
        Vestido v = new Vestido("VES-1", "Floral", "Verde", "M", 50.0,
                Categoria.MULHER, colecao, true);
        assertEquals("Vestido comprido Floral Verde (Tamanho: M)", v.obterDescricaoVenda());
    }

    @Test
    void casacoImpermeavelCustaMais() {
        Casaco normal = new Casaco("CAS-1", "Parka", "Preto", "L", 100.0,
                Categoria.HOMEM, colecao, false);
        Casaco imper = new Casaco("CAS-2", "Parka", "Preto", "L", 100.0,
                Categoria.HOMEM, colecao, true);
        assertEquals(123.00, normal.calcularPrecoFinal(), 0.001);
        assertEquals(129.15, imper.calcularPrecoFinal(), 0.001);
    }

    @Test
    void polimorfismoNaListaDeProdutos() {
        List<Produto> produtos = List.of(
                new Camisola("A", "A", "Preto", "S", 10.0, Categoria.MULHER, colecao),
                new Calca("B", "B", "Preto", "38", 10.0, Categoria.MULHER, colecao),
                new Vestido("C", "C", "Preto", "S", 10.0, Categoria.MULHER, colecao, false),
                new Casaco("D", "D", "Preto", "S", 20.0, Categoria.MULHER, colecao, true));
        double total = 0;
        for (Produto p : produtos) {
            total += p.calcularPrecoFinal();
        }
        // 12,50 + 12,30 + 12,30 + (24,60 × 1,05 = 25,83)
        assertEquals(62.93, total, 0.001);
    }
}
