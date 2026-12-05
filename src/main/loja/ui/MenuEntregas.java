package loja.ui;

import java.time.LocalDate;
import java.util.List;

import loja.cliente.Cliente;
import loja.cliente.Morada;
import loja.persistencia.DadosLoja;
import loja.venda.Encomenda;
import loja.venda.Entrega;

/**
 * Menu de entregas ao domicílio em modo texto: planear, expedir, confirmar,
 * devolver e reagendar.
 * <p>
 * Só se planeiam entregas de encomendas <b>pagas</b> e com cliente (a
 * morada de entrega é uma das moradas do cliente). Expedir e confirmar a
 * entrega atualizam também o estado da encomenda. Os erros das regras de
 * negócio são mostrados ao utilizador e o menu continua.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Entrega
 */
public class MenuEntregas {

    /** Prazo máximo de entrega aceite, em dias. */
    private static final int MAXIMO_DIAS = 60;

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Dados da loja. */
    private final DadosLoja dados;

    /**
     * Cria o menu de entregas.
     *
     * @param consola consola de onde se leem as opções
     * @param dados   os dados da loja
     */
    public MenuEntregas(Consola consola, DadosLoja dados) {
        this.consola = consola;
        this.dados = dados;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Entregas");
            System.out.println("1. Planear entrega");
            System.out.println("2. Listar entregas");
            System.out.println("3. Expedir (enviar à transportadora)");
            System.out.println("4. Confirmar entrega");
            System.out.println("5. Registar devolução");
            System.out.println("6. Reagendar");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 6);
            try {
                switch (opcao) {
                    case 1 -> planear();
                    case 2 -> listar();
                    case 3 -> expedir();
                    case 4 -> confirmar();
                    case 5 -> devolver();
                    case 6 -> reagendar();
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Planeia a entrega de uma encomenda paga, numa das moradas do cliente.
     */
    private void planear() {
        int numero = consola.lerInt("Número da encomenda: ", 1, Integer.MAX_VALUE);
        Encomenda encomenda = dados.procurarEncomenda(numero);
        if (encomenda == null) {
            throw new IllegalArgumentException("Encomenda não encontrada: #" + numero);
        }
        if (!encomenda.getEstado().estaPaga()) {
            throw new IllegalStateException("Só se planeiam entregas de encomendas pagas.");
        }
        if (dados.procurarEntrega(numero) != null) {
            throw new IllegalStateException("A encomenda #" + numero + " já tem uma entrega planeada.");
        }
        Cliente cliente = encomenda.getCliente();
        if (cliente == null) {
            throw new IllegalStateException(
                    "As entregas ao domicílio precisam de um cliente com morada.");
        }
        List<Morada> moradas = cliente.getMoradas();
        if (moradas.isEmpty()) {
            throw new IllegalStateException(
                    "O cliente não tem moradas (acrescente uma no menu Clientes).");
        }
        for (int i = 0; i < moradas.size(); i++) {
            System.out.println((i + 1) + ". " + moradas.get(i));
        }
        int escolha = consola.lerInt("Morada de entrega: ", 1, moradas.size());
        String transportadora = consola.lerTexto("Transportadora: ");
        int dias = consola.lerInt("Prazo de entrega (dias): ", 1, MAXIMO_DIAS);
        Entrega entrega = new Entrega(encomenda, moradas.get(escolha - 1), transportadora,
                LocalDate.now().plusDays(dias));
        dados.getEntregas().add(entrega);
        System.out.println("Entrega planeada: " + entrega);
    }

    /**
     * Lista todas as entregas e assinala as atrasadas.
     */
    private void listar() {
        if (dados.getEntregas().isEmpty()) {
            System.out.println("Ainda não há entregas.");
            return;
        }
        LocalDate hoje = LocalDate.now();
        for (Entrega entrega : dados.getEntregas()) {
            System.out.println(entrega + (entrega.estaAtrasada(hoje) ? "  [ATRASADA]" : ""));
        }
    }

    /**
     * Entrega a encomenda à transportadora (a encomenda fica ENVIADA).
     */
    private void expedir() {
        Entrega entrega = pedirEntrega();
        entrega.expedir();
        System.out.println("Entrega expedida: " + entrega);
    }

    /**
     * Confirma que o cliente recebeu a encomenda (fica ENTREGUE).
     */
    private void confirmar() {
        Entrega entrega = pedirEntrega();
        entrega.confirmarEntrega();
        System.out.println("Entrega confirmada: " + entrega);
    }

    /**
     * Regista que a entrega foi devolvida.
     */
    private void devolver() {
        Entrega entrega = pedirEntrega();
        entrega.devolver();
        System.out.println("Devolução registada: " + entrega);
    }

    /**
     * Muda a data prevista de uma entrega.
     */
    private void reagendar() {
        Entrega entrega = pedirEntrega();
        int dias = consola.lerInt("Novo prazo de entrega (dias a partir de hoje): ", 1, MAXIMO_DIAS);
        entrega.reagendar(LocalDate.now().plusDays(dias));
        System.out.println("Entrega reagendada: " + entrega);
    }

    /**
     * Pede o número de uma encomenda e devolve a entrega dela.
     *
     * @return a entrega escolhida
     * @throws IllegalArgumentException se a encomenda não tiver entrega
     */
    private Entrega pedirEntrega() {
        int numero = consola.lerInt("Número da encomenda: ", 1, Integer.MAX_VALUE);
        Entrega entrega = dados.procurarEntrega(numero);
        if (entrega == null) {
            throw new IllegalArgumentException("Não há entrega para a encomenda #" + numero + ".");
        }
        return entrega;
    }
}
