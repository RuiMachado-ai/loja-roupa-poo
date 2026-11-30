package loja.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários de {@link Pessoa}, {@link Cliente} e {@link Morada}.
 */
class ClienteTest {

    private Cliente cliente;

    @BeforeEach
    void criarCliente() {
        cliente = new Cliente("Ana Costa", "123456789", "ana@mail.pt", "912345678");
    }

    @Test
    void nifComMenosDe9DigitosLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente("Ana", "1234"));
    }

    @Test
    void emailSemArrobaLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Ana", "123456789", "ana.mail.pt", null));
    }

    @Test
    void construtorCurtoDeixaContactosVazios() {
        Cliente c = new Cliente("Rui", "987654321");
        assertEquals("", c.getEmail());
        assertEquals("", c.getTelefone());
    }

    @Test
    void semMoradasAPrincipalENula() {
        assertNull(cliente.getMoradaPrincipal());
    }

    @Test
    void adicionarMoradaComOverloading() {
        assertTrue(cliente.adicionarMorada(new Morada("Rua A, 1", "6200-001", "Covilhã")));
        assertTrue(cliente.adicionarMorada("Rua B, 2", "6200-002", "Covilhã"));
        assertEquals(2, cliente.getMoradas().size());
        assertEquals("Rua A, 1", cliente.getMoradaPrincipal().getRua());
    }

    @Test
    void moradaRepetidaNaoEAdicionada() {
        cliente.adicionarMorada("Rua A, 1", "6200-001", "Covilhã");
        assertFalse(cliente.adicionarMorada("rua a, 1", "6200-001", "Covilhã"));
        assertEquals(1, cliente.getMoradas().size());
    }

    @Test
    void codigoPostalInvalidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Morada("Rua", "6200", "Covilhã"));
    }

    @Test
    void clientesComMesmoNifSaoIguais() {
        assertEquals(cliente, new Cliente("Outro Nome", "123456789"));
    }

    @Test
    void listaDeMoradasNaoPodeSerAlteradaPorFora() {
        assertThrows(UnsupportedOperationException.class,
                () -> cliente.getMoradas().add(new Morada("Rua", "6200-001", "Covilhã")));
    }

    @Test
    void toStringMostraTipoNomeENif() {
        assertTrue(cliente.toString().startsWith("Cliente: Ana Costa (NIF 123456789)"));
    }
}