package loja.venda;

/**
 * Contrato de qualquer coisa que pode ser impressa no ecrã como documento.
 * <p>
 * <b>INTERFACE</b> - implementada por {@link Documento} (faturas e talões).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public interface Imprimivel {

    /**
     * Gera o texto completo do documento.
     *
     * @return o texto pronto a mostrar
     */
    String gerarTexto();

    /**
     * Mostra o documento na consola.
     * <p>
     * Método {@code default}: quem implementa a interface recebe-o já feito.
     * </p>
     */
    default void imprimir() {
        System.out.println(gerarTexto());
    }
}
