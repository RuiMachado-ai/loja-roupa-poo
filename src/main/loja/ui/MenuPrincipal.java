package loja.ui;

import java.util.List;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;
import loja.produto.Produto;

/**
 * Menu principal da aplicação em modo texto.
 * <p>
 * Liga os menus de cada módulo. Os módulos que ainda não estão prontos mostram
 * apenas uma mensagem e serão ligados à medida que forem sendo acrescentados.
 * Os dados vivem num {@link DadosLoja}, que o {@code Main} guarda em ficheiro.
 * </p>
 *
 * @author Rui Machado
 * @version 1.3
 * @since 2026
 */
public class MenuPrincipal {

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Dados da loja (clientes, produtos, stock, encomendas...). */
    private final DadosLoja dados;

    /**
     * Cria o menu principal com dados vazios.
     * <p>
     * <b>OVERLOADING 1/2</b> (construtor).
     * </p>
     *
     * @param consola consola de onde se leem as opções
     */
    public MenuPrincipal(Consola consola) {
        this(consola, new DadosLoja());
    }

    /**
     * Cria o menu principal com dados já existentes (ex: carregados do ficheiro).
     * <p>
     * <b>OVERLOADING 2/2</b> (construtor).
     * </p>
     *
     * @param consola consola de onde se leem as opções
     * @param dados   os dados da loja
     */
    public MenuPrincipal(Consola consola, DadosLoja dados) {
        this.consola = consola;
        this.dados = dados;
    }

    /**
     * Obtém os dados da loja.
     *
     * @return os dados da loja
     */
    public DadosLoja getDados() {
        return dados;
    }

    /**
     * Obtém a lista de clientes registados.
     *
     * @return a lista de clientes
     */
    public List<Cliente> getClientes() {
        return dados.getClientes();
    }

    /**
     * Obtém a lista de produtos registados.
     *
     * @return a lista de produtos
     */
    public List<Produto> getProdutos() {
        return dados.getProdutos();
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
                case 1 -> new MenuClientes(consola, getClientes()).executar();
                case 2 -> new MenuProdutos(consola, getProdutos()).executar();
                case 3 -> new MenuStock(consola, dados).executar();
                case 4 -> new MenuEncomendas(consola, dados).executar();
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
