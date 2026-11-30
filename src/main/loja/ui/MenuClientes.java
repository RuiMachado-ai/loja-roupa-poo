package loja.ui;

import java.util.List;

import loja.cliente.Cliente;
import loja.cliente.Pessoa;

/**
 * Menu de gestão de clientes em modo texto.
 * <p>
 * Permite registar clientes, listá-los, procurá-los pelo NIF e acrescentar
 * moradas.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Cliente
 * @see Consola
 */
public class MenuClientes {

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Lista de clientes partilhada com o menu principal. */
    private final List<Cliente> clientes;

    /**
     * Cria o menu de clientes.
     *
     * @param consola  consola de onde se leem os dados
     * @param clientes lista onde os clientes são guardados
     */
    public MenuClientes(Consola consola, List<Cliente> clientes) {
        this.consola = consola;
        this.clientes = clientes;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Clientes");
            System.out.println("1. Novo cliente");
            System.out.println("2. Listar clientes");
            System.out.println("3. Procurar por NIF");
            System.out.println("4. Adicionar morada");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 4);
            switch (opcao) {
                case 1 -> novoCliente();
                case 2 -> listarClientes();
                case 3 -> procurarCliente();
                case 4 -> adicionarMorada();
                default -> { }
            }
        } while (opcao != 0);
    }

    /**
     * Procura um cliente pelo NIF.
     *
     * @param nif o NIF a procurar
     * @return o cliente, ou {@code null} se não existir
     */
    public Cliente procurarPorNif(String nif) {
        for (Cliente c : clientes) {
            if (c.getNif().equals(nif.trim())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Pede os dados e regista um novo cliente.
     */
    private void novoCliente() {
        String nome = consola.lerTexto("Nome: ");
        String nif = consola.lerTexto("NIF (9 dígitos): ");
        if (!Pessoa.nifValido(nif)) {
            System.out.println("NIF inválido: tem de ter 9 dígitos.");
            return;
        }
        if (procurarPorNif(nif) != null) {
            System.out.println("Já existe um cliente com esse NIF.");
            return;
        }
        String email = consola.lerTextoOpcional("Email (opcional): ");
        String telefone = consola.lerTextoOpcional("Telefone (opcional): ");
        try {
            clientes.add(new Cliente(nome, nif, email, telefone));
            System.out.println("Cliente registado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        }
    }

    /**
     * Mostra todos os clientes registados.
     */
    private void listarClientes() {
        if (clientes.isEmpty()) {
            System.out.println("Ainda não há clientes registados.");
            return;
        }
        for (Cliente c : clientes) {
            System.out.println(c);
        }
    }

    /**
     * Pede um NIF e mostra o cliente correspondente.
     */
    private void procurarCliente() {
        Cliente c = procurarPorNif(consola.lerTexto("NIF: "));
        System.out.println(c == null ? "Cliente não encontrado." : c);
    }

    /**
     * Pede um NIF e os dados de uma morada, e acrescenta-a ao cliente.
     */
    private void adicionarMorada() {
        Cliente c = procurarPorNif(consola.lerTexto("NIF do cliente: "));
        if (c == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        String rua = consola.lerTexto("Rua: ");
        String codigoPostal = consola.lerTexto("Código postal (1234-567): ");
        String localidade = consola.lerTexto("Localidade: ");
        try {
            boolean nova = c.adicionarMorada(rua, codigoPostal, localidade);
            System.out.println(nova ? "Morada adicionada." : "Essa morada já existe.");
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        }
    }
}
