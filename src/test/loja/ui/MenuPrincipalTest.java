package loja.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Scanner;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuPrincipal}, simulando o que o utilizador escreve.
 */
class MenuPrincipalTest {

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
    void sairTerminaOMenu() {
        MenuPrincipal menu = new MenuPrincipal(consolaCom("0"));
        assertDoesNotThrow(menu::executar);
    }

    @Test
    void menusDeStockEEncomendasVoltamAoMenuPrincipal() {
        MenuPrincipal menu = new MenuPrincipal(consolaCom("3", "0", "4", "0", "0"));
        assertDoesNotThrow(menu::executar);
    }

    @Test
    void relatoriosAindaEmDesenvolvimentoVoltaAoMenu() {
        MenuPrincipal menu = new MenuPrincipal(consolaCom("5", "0"));
        assertDoesNotThrow(menu::executar);
    }

    @Test
    void clientesGuardaNaListaDoMenuPrincipal() {
        MenuPrincipal menu = new MenuPrincipal(
                consolaCom("1", "1", "Ana", "123456789", "", "", "0", "0"));
        menu.executar();
        assertEquals(1, menu.getClientes().size());
    }

    @Test
    void produtosGuardaNaListaDoMenuPrincipal() {
        MenuPrincipal menu = new MenuPrincipal(consolaCom("2", "1", "1", "CAM-1", "Básica",
                "Branco", "M", "20", "4", "Inverno", "2026", "4", "0", "0"));
        menu.executar();
        assertEquals(1, menu.getProdutos().size());
    }

    @Test
    void usaOsDadosRecebidos() {
        DadosLoja dados = new DadosLoja();
        dados.getClientes().add(new Cliente("Ana", "123456789"));
        MenuPrincipal menu = new MenuPrincipal(consolaCom("0"), dados);
        assertEquals(1, menu.getClientes().size());
        assertEquals(dados, menu.getDados());
    }
}
