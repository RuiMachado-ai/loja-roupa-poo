package loja.ui;

import java.util.ArrayList;
import java.util.List;

import loja.cliente.Cliente;
import loja.produto.Produto;

/**
 * Menu principal da aplicação em modo texto.
 * <p>
 * Liga os menus de cada módulo. Os módulos que ainda não estão prontos mostram
 * apenas uma mensagem e serão ligados à medida que forem sendo acrescentados.
 * </p>
 *
 * @author Rui Machado
 * @version 1.1
 * @since 2026
 */
public class MenuPrincipal {

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Clientes registados (em memória, por agora). */
    private final List<Cliente> clientes = new ArrayList<>();

    /** Produtos registados (em memória, por agora). */
    private final List<Produto> produtos = new ArrayList<>();

    /**
     * Cria o menu principal.
     *
     * @param consola consola de onde se leem as opções
     */
    public MenuPrincipal(Consola consola) {
        this.consola = consola;
    }

    /**
     * Obtém a lista de clientes registados.
     *
     * @return a lista de clientes
     */
    public List<Cliente> getClientes() {
        return clientes;
    }

    /**
     * Obtém a lista de produtos registados.
     *
     * @return a lista de produtos
     */
    public List<Produto> getProdutos() {
        return produtos;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador escolher sair.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("LOJA DE VESTUÁRIO");
            System.out.println("1. Clientes");
            System.out.println("2. Produtos");
            System.out.println("3. Stock");
            System.out.println("4. Encomendas");
            System.out.println("5. Relatórios");
            System.out.println("0. Sair");
            opcao = consola.lerInt("Opção: ", 0, 5);
            switch (opcao) {
                case 1 -> new MenuClientes(consola, clientes).executar();
                case 2 -> new MenuProdutos(consola, produtos).executar();
                case 3 -> emDesenvolvimento("Stock");
                case 4 -> emDesenvolvimento("Encomendas");
                case 5 -> emDesenvolvimento("Relatórios");
                default -> System.out.println("Até à próxima!");
            }
        } while (opcao != 0);
    }

    /**
     * Informa que um módulo ainda não está disponível.
     *
     * @param modulo nome do módulo
     */
    private void emDesenvolvimento(String modulo) {
        System.out.println("O módulo " + modulo + " ainda está em desenvolvimento.");
    }
}
