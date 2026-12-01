package loja.stock;

import java.util.ArrayList;
import java.util.List;

/**
 * Alerta de que um produto está abaixo do stock mínimo num local.
 * <p>
 * Também sugere quantas unidades encomendar: o suficiente para ficar com
 * o dobro do mínimo.
 * </p>
 *
 * @author Marcus
 * @version 1.0
 * @since 2026
 */
public class AlertaRutura {

    /** Local onde falta stock. */
    private final Local local;

    /** Código do produto em falta. */
    private final String codigoProduto;

    /** Unidades no momento do alerta. */
    private final int quantidadeAtual;

    /** Stock mínimo do produto nesse local. */
    private final int minimo;

    /**
     * Cria um alerta com os valores atuais do local.
     *
     * @param local         o local
     * @param codigoProduto o código do produto
     */
    public AlertaRutura(Local local, String codigoProduto) {
        this.local = local;
        this.codigoProduto = codigoProduto.trim().toUpperCase();
        this.quantidadeAtual = local.getQuantidade(codigoProduto);
        this.minimo = local.getStockMinimo(codigoProduto);
    }

    /**
     * Procura todos os produtos em rutura num local.
     *
     * @param local o local a verificar
     * @return a lista de alertas (vazia se estiver tudo bem)
     */
    public static List<AlertaRutura> verificar(Local local) {
        List<AlertaRutura> alertas = new ArrayList<>();
        for (String codigo : local.getCodigosProdutos()) {
            if (local.estaEmRutura(codigo)) {
                alertas.add(new AlertaRutura(local, codigo));
            }
        }
        return alertas;
    }

    /**
     * Calcula quantas unidades faltam para chegar ao mínimo.
     *
     * @return as unidades em falta
     */
    public int getQuantidadeEmFalta() {
        return Math.max(0, minimo - quantidadeAtual);
    }

    /**
     * Sugere quantas unidades encomendar ao fornecedor: o suficiente para
     * ficar com o dobro do mínimo.
     *
     * @return a quantidade sugerida (pelo menos 1)
     */
    public int getQuantidadeSugerida() {
        return Math.max(1, minimo * 2 - quantidadeAtual);
    }

    /**
     * Obtém o local.
     *
     * @return o local em rutura
     */
    public Local getLocal() {
        return local;
    }

    /**
     * Obtém o código do produto.
     *
     * @return o código do produto em falta
     */
    public String getCodigoProduto() {
        return codigoProduto;
    }

    /**
     * Obtém as unidades no momento do alerta.
     *
     * @return as unidades atuais
     */
    public int getQuantidadeAtual() {
        return quantidadeAtual;
    }

    /**
     * Obtém o mínimo.
     *
     * @return o stock mínimo
     */
    public int getMinimo() {
        return minimo;
    }

    /**
     * <b>OVERRIDING</b> - mensagem do alerta.
     *
     * @return ex: "⚠ RUTURA CAM-1 em Loja Centro: 2/5 → encomendar 8"
     */
    @Override
    public String toString() {
        return String.format("⚠ RUTURA %s em %s: %d/%d → encomendar %d",
                codigoProduto, local.getNome(), quantidadeAtual, minimo, getQuantidadeSugerida());
    }
}
