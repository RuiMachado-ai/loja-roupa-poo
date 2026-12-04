package loja;

import java.io.IOException;

import loja.persistencia.DadosLoja;
import loja.persistencia.Repositorio;
import loja.ui.Consola;
import loja.ui.MenuPrincipal;

/**
 * Ponto de entrada da aplicação de gestão da loja de vestuário.
 * <p>
 * Carrega os dados do ficheiro ao iniciar, arranca o menu principal em modo
 * texto (CLI) e guarda os dados ao sair.
 * </p>
 *
 * @author João Vitor Silva
 * @author Rui Machado
 * @author Marcus
 * @version 1.2
 * @since 2026
 */
public class Main {

    /** Ficheiro onde os dados da loja ficam guardados. */
    private static final String FICHEIRO_DADOS = "dados/loja.dat";

    /**
     * Construtor privado: classe utilitária, não deve ser instanciada.
     */
    private Main() {
    }

    /**
     * Inicia a aplicação.
     *
     * @param args argumentos da linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        System.out.println("Loja de Vestuário - versão 1.2");
        Repositorio repositorio = new Repositorio(FICHEIRO_DADOS);
        DadosLoja dados = carregar(repositorio);
        try {
            new MenuPrincipal(new Consola(), dados).executar();
        } catch (IllegalStateException e) {
            System.out.println("\nEntrada terminada.");
        } finally {
            guardar(repositorio, dados);
        }
    }

    /**
     * Carrega os dados do ficheiro. Se não for possível, começa sem dados.
     *
     * @param repositorio o repositório de onde carregar
     * @return os dados carregados, ou dados vazios
     */
    private static DadosLoja carregar(Repositorio repositorio) {
        try {
            DadosLoja dados = repositorio.carregar();
            if (repositorio.existe()) {
                System.out.println("Dados carregados: " + dados + ".");
            }
            return dados;
        } catch (IOException e) {
            System.out.println("Aviso: não foi possível ler " + repositorio.getFicheiro()
                    + " (" + e.getMessage() + "). A começar sem dados.");
            return new DadosLoja();
        }
    }

    /**
     * Guarda os dados no ficheiro e informa o utilizador.
     *
     * @param repositorio o repositório onde guardar
     * @param dados       os dados a guardar
     */
    private static void guardar(Repositorio repositorio, DadosLoja dados) {
        try {
            repositorio.guardar(dados);
            System.out.println("Dados guardados em " + repositorio.getFicheiro() + " (" + dados + ").");
        } catch (IOException e) {
            System.out.println("Erro ao guardar os dados: " + e.getMessage());
        }
    }
}
