package loja.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários da classe {@link Colecao} e dos enums do pacote produto.
 */
class ColecaoTest {

    @Test
    void colecoesComMesmoNomeEAnoSaoIguais() {
        Colecao a = new Colecao("Básicos", 2026, Estacao.TODO_O_ANO);
        Colecao b = new Colecao("básicos", 2026, Estacao.TODO_O_ANO);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void colecoesDeAnosDiferentesSaoDiferentes() {
        assertNotEquals(new Colecao("Verão", 2025, Estacao.VERAO),
                new Colecao("Verão", 2026, Estacao.VERAO));
    }

    @Test
    void nomeVazioLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Colecao("  ", 2026, Estacao.INVERNO));
    }

    @Test
    void estacaoNulaLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Colecao("Inverno", 2026, null));
    }

    @Test
    void toStringUsaNomesLegiveis() {
        assertEquals("Criança", Categoria.CRIANCA.toString());
        assertEquals("Outono/Inverno 2026 (Inverno)",
                new Colecao("Outono/Inverno", 2026, Estacao.INVERNO).toString());
    }
}
