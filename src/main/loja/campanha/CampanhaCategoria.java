package loja.campanha;

import java.time.LocalDate;
import java.util.Objects;

import loja.cliente.Cliente;
import loja.produto.Categoria;
import loja.produto.Produto;

/**
 * Campanha de desconto só numa categoria (ex: "30% em Criança").
 * <p>
 * <b>HERANÇA</b> - estende {@link Campanha}.
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 */
public class CampanhaCategoria extends Campanha {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Categoria com desconto. */
    private final Categoria categoria;

    /** Percentagem de desconto (0-100). */
    private final double percentagem;

    /**
     * Cria uma campanha para uma categoria.
     *
     * @param codigo      código único
     * @param nome        nome da campanha
     * @param dataInicio  primeiro dia
     * @param dataFim     último dia
     * @param categoria   categoria com desconto
     * @param percentagem percentagem de desconto (0 a 100)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public CampanhaCategoria(String codigo, String nome, LocalDate dataInicio,
                             LocalDate dataFim, Categoria categoria, double percentagem) {
        super(codigo, nome, dataInicio, dataFim);
        this.categoria = Objects.requireNonNull(categoria, "A categoria é obrigatória.");
        this.percentagem = validarPercentagem(percentagem);
    }

    /**
     * Obtém a categoria da campanha.
     *
     * @return a categoria com desconto
     */
    public Categoria getCategoria() {
        return categoria;
    }

    /**
     * <b>OVERRIDING</b> - só se aplica a produtos da categoria.
     *
     * @param produto o produto
     * @param cliente o cliente (ignorado)
     * @return {@code true} se o produto for da categoria da campanha
     */
    @Override
    public boolean aplicaA(Produto produto, Cliente cliente) {
        return produto.getCategoria() == categoria;
    }

    /**
     * <b>OVERRIDING</b> - percentagem fixa.
     *
     * @param cliente o cliente (ignorado)
     * @return a percentagem da campanha
     */
    @Override
    public double getPercentagem(Cliente cliente) {
        return percentagem;
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return texto como "30% em Criança"
     */
    @Override
    public String getDescricaoRegra() {
        return String.format("%.0f%% em %s", percentagem, categoria);
    }
}
