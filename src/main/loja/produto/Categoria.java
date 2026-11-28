package loja.produto;

/**
 * Público-alvo de um produto de vestuário.
 * <p>
 * Substitui as {@code String} usadas no trabalho antigo, evitando erros
 * de escrita (ex: "calça" vs "calca") e permitindo filtrar o catálogo.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public enum Categoria {

    /** Vestuário de senhora. */
    MULHER("Mulher"),

    /** Vestuário de homem. */
    HOMEM("Homem"),

    /** Vestuário de criança. */
    CRIANCA("Criança"),

    /** Vestuário para qualquer género. */
    UNISSEXO("Unissexo");

    /** Nome apresentado ao utilizador. */
    private final String descricao;

    /**
     * Construtor do enum.
     *
     * @param descricao nome apresentado ao utilizador
     */
    Categoria(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Obtém o nome da categoria para apresentar ao utilizador.
     *
     * @return o nome legível da categoria
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * <b>OVERRIDING</b> - devolve o nome legível em vez do nome da constante.
     *
     * @return o nome legível da categoria
     */
    @Override
    public String toString() {
        return descricao;
    }
}
