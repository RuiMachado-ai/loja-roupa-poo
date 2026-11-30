package loja.ui;

import java.util.Scanner;

/**
 * Leitura segura de dados do teclado para os menus em modo texto.
 * <p>
 * No trabalho antigo, {@code scanner.nextInt()} rebentava o programa se o
 * utilizador escrevesse letras. Aqui tudo é lido com {@code nextLine()} e
 * convertido com validação: se o valor for inválido, mostra o erro e volta
 * a perguntar.
 * </p>
 * <p>
 * Pode receber um {@link Scanner} próprio no construtor, o que permite
 * testar a classe com texto em vez do teclado.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 */
public class Consola {

    /** Origem dos dados (teclado ou texto, nos testes). */
    private final Scanner scanner;

    /**
     * Cria uma consola que lê do teclado.
     * <p>
     * <b>OVERLOADING</b> (construtor) - versão normal da aplicação.
     * </p>
     */
    public Consola() {
        this(new Scanner(System.in));
    }

    /**
     * Cria uma consola que lê de um {@link Scanner} à escolha.
     * <p>
     * <b>OVERLOADING</b> (construtor) - usado nos testes.
     * </p>
     *
     * @param scanner de onde ler os dados
     */
    public Consola(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Mostra a pergunta e lê uma linha.
     *
     * @param pergunta texto a mostrar
     * @return a linha lida, sem espaços nas pontas
     * @throws IllegalStateException se já não houver mais dados para ler
     */
    private String lerLinha(String pergunta) {
        System.out.print(pergunta);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Não há mais dados para ler.");
        }
        return scanner.nextLine().trim();
    }

    /**
     * Lê um texto obrigatório (repete enquanto estiver vazio).
     *
     * @param pergunta texto a mostrar
     * @return o texto escrito, nunca vazio
     */
    public String lerTexto(String pergunta) {
        while (true) {
            String linha = lerLinha(pergunta);
            if (!linha.isEmpty()) {
                return linha;
            }
            System.out.println("  ✗ Este campo é obrigatório.");
        }
    }

    /**
     * Lê um texto que pode ficar vazio.
     *
     * @param pergunta texto a mostrar
     * @return o texto escrito, ou texto vazio
     */
    public String lerTextoOpcional(String pergunta) {
        return lerLinha(pergunta);
    }

    /**
     * Lê um número inteiro (repete enquanto não for válido).
     * <p>
     * <b>OVERLOADING 1/2</b> - aceita qualquer inteiro.
     * </p>
     *
     * @param pergunta texto a mostrar
     * @return o número lido
     */
    public int lerInt(String pergunta) {
        return lerInt(pergunta, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Lê um número inteiro dentro de um intervalo.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o mínimo e o máximo.
     * </p>
     *
     * @param pergunta texto a mostrar
     * @param min      valor mínimo aceite
     * @param max      valor máximo aceite
     * @return o número lido, entre {@code min} e {@code max}
     */
    public int lerInt(String pergunta, int min, int max) {
        while (true) {
            String linha = lerLinha(pergunta);
            try {
                int valor = Integer.parseInt(linha);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.printf("  ✗ Escolha um valor entre %d e %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Escreva um número inteiro.");
            }
        }
    }

    /**
     * Lê um número decimal (aceita vírgula ou ponto).
     * <p>
     * <b>OVERLOADING 1/2</b> - aceita qualquer valor.
     * </p>
     *
     * @param pergunta texto a mostrar
     * @return o número lido
     */
    public double lerDouble(String pergunta) {
        return lerDouble(pergunta, -Double.MAX_VALUE);
    }

    /**
     * Lê um número decimal com valor mínimo (ex: preços maiores que 0).
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o mínimo.
     * </p>
     *
     * @param pergunta texto a mostrar
     * @param min      valor mínimo aceite
     * @return o número lido, maior ou igual a {@code min}
     */
    public double lerDouble(String pergunta, double min) {
        while (true) {
            String linha = lerLinha(pergunta).replace(',', '.');
            try {
                double valor = Double.parseDouble(linha);
                if (valor >= min) {
                    return valor;
                }
                System.out.printf("  ✗ O valor tem de ser pelo menos %.2f.%n", min);
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Escreva um número (ex: 19,99).");
            }
        }
    }

    /**
     * Faz uma pergunta de sim/não.
     *
     * @param pergunta texto a mostrar (sem o "(S/N)")
     * @return {@code true} se responder S ou SIM
     */
    public boolean lerSimNao(String pergunta) {
        while (true) {
            String linha = lerLinha(pergunta + " (S/N): ").toUpperCase();
            if (linha.equals("S") || linha.equals("SIM")) {
                return true;
            }
            if (linha.equals("N") || linha.equals("NAO") || linha.equals("NÃO")) {
                return false;
            }
            System.out.println("  ✗ Responda S ou N.");
        }
    }

    /**
     * Mostra um título com moldura.
     *
     * @param titulo o texto do título
     */
    public void mostrarTitulo(String titulo) {
        String linha = "═".repeat(titulo.length() + 4);
        System.out.println();
        System.out.println(linha);
        System.out.println("  " + titulo);
        System.out.println(linha);
    }
}