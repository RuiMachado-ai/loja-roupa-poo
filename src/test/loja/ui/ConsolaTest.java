package loja.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários da {@link Consola}, simulando o que o utilizador escreve.
 */
class ConsolaTest {

    /**
     * Cria uma consola que lê as linhas dadas, como se fossem escritas no teclado.
     *
     * @param linhas linhas que o "utilizador" escreve
     * @return a consola de teste
     */
    private Consola consolaCom(String... linhas) {
        return new Consola(new Scanner(String.join("\n", linhas) + "\n"));
    }

    @Test
    void lerIntIgnoraLetrasEPedeOutraVez() {
        assertEquals(42, consolaCom("abc", "42").lerInt("Número: "));
    }

    @Test
    void lerIntRespeitaOIntervalo() {
        assertEquals(3, consolaCom("0", "9", "3").lerInt("Opção: ", 1, 5));
    }

    @Test
    void lerDoubleAceitaVirgula() {
        assertEquals(19.99, consolaCom("19,99").lerDouble("Preço: "), 0.001);
    }

    @Test
    void lerDoubleRespeitaOMinimo() {
        assertEquals(5.0, consolaCom("-1", "5").lerDouble("Preço: ", 0.01), 0.001);
    }

    @Test
    void lerTextoNaoAceitaVazio() {
        assertEquals("Ana", consolaCom("", "   ", "Ana").lerTexto("Nome: "));
    }

    @Test
    void lerTextoOpcionalAceitaVazio() {
        assertEquals("", consolaCom("").lerTextoOpcional("Email: "));
    }

    @Test
    void lerSimNao() {
        assertTrue(consolaCom("talvez", "sim").lerSimNao("Guardar?"));
        assertFalse(consolaCom("n").lerSimNao("Guardar?"));
    }

    @Test
    void semMaisDadosLancaExcecao() {
        Consola c = new Consola(new Scanner(""));
        assertThrows(IllegalStateException.class, () -> c.lerTexto("Nome: "));
    }
}