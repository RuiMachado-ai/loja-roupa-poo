package loja.campanha;

import java.time.LocalDate;
import java.util.Objects;

import loja.cliente.Cliente;
import loja.cliente.NivelFidelizacao;
import loja.produto.Produto;

/**
 * Campanha direcionada a clientes fidelizados.
 * <p>
 * <b>HERANÇA</b> - estende {@link Campanha}. Só se aplica a clientes com
 * nível igual ou acima do mínimo, e o desconto é o do nível do cliente
 * (Prata 5%, Ouro 10%).
 * </p>
 *
 * @author João Vitor Silva
 * @version 1.0
 * @since 2026
 * @see NivelFidelizacao
 */
public class CampanhaFidelizacao extends Campanha {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Nível mínimo para ter direito ao desconto. */
    private final NivelFidelizacao nivelMinimo;

    /**
     * Cria uma campanha de fidelização.
     *
     * @param codigo      código único
     * @param nome        nome da campanha
     * @param dataInicio  primeiro dia
     * @param dataFim     último dia
     * @param nivelMinimo nível mínimo do cliente
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public CampanhaFidelizacao(String codigo, String nome, LocalDate dataInicio,
                               LocalDate dataFim, NivelFidelizacao nivelMinimo) {
        super(codigo, nome, dataInicio, dataFim);
        this.nivelMinimo = Objects.requireNonNull(nivelMinimo, "O nível mínimo é obrigatório.");
    }

    /**
     * Obtém o nível mínimo.
     *
     * @return o nível mínimo do cliente
     */
    public NivelFidelizacao getNivelMinimo() {
        return nivelMinimo;
    }

    /**
     * <b>OVERRIDING</b> - só se aplica a clientes identificados, com nível
     * suficiente e que tenham algum desconto no seu nível.
     *
     * @param produto o produto (ignorado)
     * @param cliente o cliente
     * @return {@code true} se o cliente tiver direito ao desconto
     */
    @Override
    public boolean aplicaA(Produto produto, Cliente cliente) {
        if (cliente == null) {
            return false;
        }
        NivelFidelizacao nivel = cliente.getNivel();
        return nivel.compareTo(nivelMinimo) >= 0 && nivel.getDescontoPercentual() > 0;
    }

    /**
     * <b>OVERRIDING</b> - a percentagem depende do nível do cliente.
     *
     * @param cliente o cliente
     * @return a percentagem do nível do cliente
     */
    @Override
    public double getPercentagem(Cliente cliente) {
        return cliente.getNivel().getDescontoPercentual();
    }

    /**
     * <b>OVERRIDING</b>.
     *
     * @return texto como "desconto de nível para clientes Prata ou superior"
     */
    @Override
    public String getDescricaoRegra() {
        return "desconto de nível para clientes " + nivelMinimo + " ou superior";
    }
}
