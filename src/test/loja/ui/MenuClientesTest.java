package loja.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import loja.cliente.Cliente;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuClientes}, simulando o que o utilizador escreve.
 */
class MenuClientesTest {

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
    void registaUmNovoCliente() {
        List<Cliente> clientes = new ArrayList<>();
        new MenuClientes(consolaCom("1", "Ana Costa", "123456789", "ana@mail.pt", "912345678", "0"),
                clientes).executar();
        assertEquals(1, clientes.size());
        assertEquals("Ana Costa", clientes.get(0).getNome());
    }

    @Test
    void naoRegistaNifInvalido() {
        List<Cliente> clientes = new ArrayList<>();
        new MenuClientes(consolaCom("1", "Ana", "123", "0"), clientes).executar();
        assertEquals(0, clientes.size());
    }

    @Test
    void naoRegistaNifRepetido() {
        List<Cliente> clientes = new ArrayList<>();
        new MenuClientes(consolaCom("1", "Ana", "123456789", "", "", "1", "Rui", "123456789", "0"),
                clientes).executar();
        assertEquals(1, clientes.size());
    }

    @Test
    void procuraPorNif() {
        List<Cliente> clientes = new ArrayList<>();
        clientes.add(new Cliente("Ana", "123456789"));
        MenuClientes menu = new MenuClientes(consolaCom("0"), clientes);
        assertNotNull(menu.procurarPorNif("123456789"));
        assertNull(menu.procurarPorNif("987654321"));
    }

    @Test
    void adicionaMoradaAUmCliente() {
        List<Cliente> clientes = new ArrayList<>();
        clientes.add(new Cliente("Ana", "123456789"));
        new MenuClientes(consolaCom("4", "123456789", "Rua A, 1", "6200-001", "Covilhã", "0"),
                clientes).executar();
        assertEquals(1, clientes.get(0).getMoradas().size());
    }
}
