package loja.produto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Coleção de moda a que pertence um produto (ex: "Outono/Inverno 2026").
 * <p>
 * Uma coleção é identificada pelo nome e pelo ano. É imutável e
 * serializável para poder ser guardada em ficheiro com os produtos.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class Colecao implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Nome da coleção. */
    private final String nome;

    /** Ano de lançamento da coleção. */
    private final int ano;

    /** Estação a que a coleção se destina. */
    private final Estacao estacao;

    /**
     * Cria uma coleção.
     *
     * @param nome    nome da coleção (não pode ser vazio)
     * @param ano     ano de lançamento (maior que 2000)
     * @param estacao estação a que se destina (não pode ser {@code null})
     * @throws IllegalArgumentException se algum parâmetro for inválido
     */
    public Colecao(String nome, int ano, Estacao estacao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da coleção é obrigatório.");
        }
        if (ano <= 2000) {
            throw new IllegalArgumentException("Ano inválido: " + ano);
        }
        if (estacao == null) {
            throw new IllegalArgumentException("A estação é obrigatória.");
        }
        this.nome = nome.trim();
        this.ano = ano;
        this.estacao = estacao;
    }

    /**
     * Obtém o nome da coleção.
     *
     * @return o nome da coleção
     */
    public String getNome() {
        return nome;
    }

    /**
     * Obtém o ano da coleção.
     *
     * @return o ano de lançamento
     */
    public int getAno() {
        return ano;
    }

    /**
     * Obtém a estação da coleção.
     *
     * @return a estação a que se destina
     */
    public Estacao getEstacao() {
        return estacao;
    }

    /**
     * <b>OVERRIDING</b> - duas coleções são iguais se tiverem o mesmo nome
     * (ignorando maiúsculas) e o mesmo ano.
     *
     * @param o objeto a comparar
     * @return {@code true} se representarem a mesma coleção
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Colecao)) {
            return false;
        }
        Colecao outra = (Colecao) o;
        return ano == outra.ano && nome.equalsIgnoreCase(outra.nome);
    }

    /**
     * <b>OVERRIDING</b> - coerente com {@link #equals(Object)}.
     *
     * @return o código de dispersão da coleção
     */
    @Override
    public int hashCode() {
        return Objects.hash(nome.toLowerCase(), ano);
    }

    /**
     * <b>OVERRIDING</b> - representação legível da coleção.
     *
     * @return texto no formato "Nome Ano (Estação)"
     */
    @Override
    public String toString() {
        return String.format("%s %d (%s)", nome, ano, estacao);
    }
}
