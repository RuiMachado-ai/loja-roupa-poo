package loja.cliente;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import loja.produto.Categoria;
import loja.produto.Produto;

/**
 * Preferências de estilo de um cliente (CRM).
 * <p>
 * Guarda as categorias e cores de que o cliente gosta e o tamanho que
 * costuma usar. Serve para sugerir produtos e para campanhas direcionadas.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class Preferencias implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Categorias preferidas. */
    private final Set<Categoria> categorias = EnumSet.noneOf(Categoria.class);

    /** Cores preferidas, guardadas em minúsculas. */
    private final Set<String> cores = new HashSet<>();

    /** Tamanho que o cliente costuma usar (pode ser vazio). */
    private String tamanhoHabitual = "";

    /**
     * Adiciona uma categoria preferida.
     *
     * @param categoria a categoria
     */
    public void adicionarCategoria(Categoria categoria) {
        if (categoria != null) {
            categorias.add(categoria);
        }
    }

    /**
     * Adiciona uma cor preferida (não distingue maiúsculas).
     *
     * @param cor a cor
     */
    public void adicionarCor(String cor) {
        if (cor != null && !cor.isBlank()) {
            cores.add(cor.trim().toLowerCase());
        }
    }

    /**
     * Define o tamanho habitual.
     *
     * @param tamanho o tamanho, ou {@code null} para limpar
     */
    public void setTamanhoHabitual(String tamanho) {
        this.tamanhoHabitual = tamanho == null ? "" : tamanho.trim().toUpperCase();
    }

    /**
     * Obtém as categorias preferidas (só leitura).
     *
     * @return conjunto não modificável de categorias
     */
    public Set<Categoria> getCategorias() {
        return Collections.unmodifiableSet(categorias);
    }

    /**
     * Obtém as cores preferidas (só leitura).
     *
     * @return conjunto não modificável de cores, em minúsculas
     */
    public Set<String> getCores() {
        return Collections.unmodifiableSet(cores);
    }

    /**
     * Obtém o tamanho habitual.
     *
     * @return o tamanho, ou texto vazio se não estiver definido
     */
    public String getTamanhoHabitual() {
        return tamanhoHabitual;
    }

    /**
     * Verifica se um produto corresponde às preferências do cliente
     * (categoria preferida ou cor preferida).
     *
     * @param produto o produto a verificar
     * @return {@code true} se o cliente provavelmente gosta do produto
     */
    public boolean gostaDe(Produto produto) {
        if (produto == null) {
            return false;
        }
        return categorias.contains(produto.getCategoria())
                || cores.contains(produto.getCor().toLowerCase());
    }

    /**
     * <b>OVERRIDING</b> - resumo das preferências.
     *
     * @return categorias, cores e tamanho habitual
     */
    @Override
    public String toString() {
        return String.format("Categorias: %s | Cores: %s | Tamanho: %s",
                categorias, cores, tamanhoHabitual.isEmpty() ? "-" : tamanhoHabitual);
    }
}
