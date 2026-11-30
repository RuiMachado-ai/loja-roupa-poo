package loja;

import loja.ui.Consola;
import loja.ui.MenuPrincipal;

/**
 * Ponto de entrada da aplicação de gestão da loja de vestuário.
 * <p>
 * Arranca o menu principal em modo texto (CLI).
 * </p>
 *
 * @author João Vitor Silva
 * @author Rui Machado
 * @author Marcus
 * @version 1.1
 * @since 2026
 */
public class Main {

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
        System.out.println("Loja de Vestuário - versão 1.1");
        try {
            new MenuPrincipal(new Consola()).executar();
        } catch (IllegalStateException e) {
            System.out.println("\nEntrada terminada. Adeus!");
        }
    }
}
