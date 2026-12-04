package loja.relatorio;

import java.time.LocalDateTime;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import loja.cliente.Cliente;
import loja.produto.Produto;
import loja.venda.Encomenda;
import loja.venda.LinhaEncomenda;

/**
 * Relatórios estatísticos sobre as vendas da loja.
 * <p>
 * Responde às perguntas do enunciado: quais os produtos mais e menos
 * vendidos, quais os clientes com maior volume de compras e qual o valor
 * faturado por dia, semana ou mês. Só contam as encomendas <b>pagas</b>
 * (pagas, em preparação, enviadas ou entregues); as criadas e as canceladas
 * são ignoradas. Os valores incluem IVA e descontos e usam a data da
 * encomenda.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 */
public class Relatorios {

    /**
     * Período de agrupamento da faturação.
     */
    public enum Periodo {

        /** Um dia (ex: 2026-12-01). */
        DIA("dia"),

        /** Uma semana ISO (ex: 2026-S49). */
        SEMANA("semana"),

        /** Um mês (ex: 2026-12). */
        MES("mês");

        /** Nome apresentado ao utilizador. */
        private final String descricao;

        /**
         * Construtor do enum.
         *
         * @param descricao nome apresentado ao utilizador
         */
        Periodo(String descricao) {
            this.descricao = descricao;
        }

        /**
         * <b>OVERRIDING</b> - devolve o nome legível em vez do nome da constante.
         *
         * @return o nome legível do período
         */
        @Override
        public String toString() {
            return descricao;
        }
    }

    /**
     * Uma linha de um ranking.
     * <p>
     * Nos produtos: código, descrição, unidades vendidas e valor vendido.
     * Nos clientes: NIF, nome, número de encomendas e valor gasto.
     * </p>
     *
     * @param codigo     código do produto ou NIF do cliente
     * @param descricao  descrição do produto ou nome do cliente
     * @param quantidade unidades vendidas (produtos) ou número de encomendas (clientes)
     * @param valor      valor total em euros, com IVA e descontos
     */
    public record Entrada(String codigo, String descricao, int quantidade, double valor) {
    }

    /** Encomendas a analisar. */
    private final List<Encomenda> encomendas;

    /** Catálogo, para que os produtos nunca vendidos também apareçam. */
    private final List<Produto> catalogo;

    /**
     * Cria os relatórios sobre as encomendas e o catálogo dados.
     *
     * @param encomendas todas as encomendas da loja
     * @param catalogo   todos os produtos do catálogo
     * @throws IllegalArgumentException se alguma das listas for {@code null}
     */
    public Relatorios(List<Encomenda> encomendas, List<Produto> catalogo) {
        if (encomendas == null || catalogo == null) {
            throw new IllegalArgumentException("As encomendas e o catálogo são obrigatórios.");
        }
        this.encomendas = encomendas;
        this.catalogo = catalogo;
    }

    /**
     * Arredonda ao cêntimo.
     *
     * @param valor o valor
     * @return o valor arredondado a duas casas decimais
     */
    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /**
     * Obtém as encomendas que contam para as estatísticas.
     *
     * @return as encomendas pagas
     */
    private List<Encomenda> pagas() {
        List<Encomenda> resultado = new ArrayList<>();
        for (Encomenda e : encomendas) {
            if (e.getEstado().estaPaga()) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    /**
     * Copia os primeiros elementos de uma lista.
     *
     * @param lista  a lista já ordenada
     * @param limite o número máximo de elementos (pelo menos 1)
     * @return uma cópia com no máximo {@code limite} elementos
     * @throws IllegalArgumentException se o limite for menor que 1
     */
    private static List<Entrada> cortar(List<Entrada> lista, int limite) {
        if (limite < 1) {
            throw new IllegalArgumentException("O limite tem de ser pelo menos 1.");
        }
        return new ArrayList<>(lista.subList(0, Math.min(limite, lista.size())));
    }

    /**
     * Soma as unidades e o valor vendido de cada produto (os do catálogo
     * começam a zero).
     *
     * @return uma entrada por produto
     */
    private List<Entrada> vendasPorProduto() {
        Map<String, Entrada> mapa = new LinkedHashMap<>();
        for (Produto p : catalogo) {
            mapa.put(p.getCodigo().toUpperCase(),
                    new Entrada(p.getCodigo(), p.obterDescricaoVenda(), 0, 0.0));
        }
        for (Encomenda e : pagas()) {
            for (LinhaEncomenda linha : e.getLinhas()) {
                Produto p = linha.getProduto();
                String chave = p.getCodigo().toUpperCase();
                Entrada atual = mapa.getOrDefault(chave,
                        new Entrada(p.getCodigo(), p.obterDescricaoVenda(), 0, 0.0));
                mapa.put(chave, new Entrada(atual.codigo(), atual.descricao(),
                        atual.quantidade() + linha.getQuantidade(),
                        arredondar(atual.valor() + linha.getSubtotal())));
            }
        }
        return new ArrayList<>(mapa.values());
    }

    /**
     * Lista todos os produtos, do mais vendido para o menos vendido.
     * <p>
     * <b>OVERLOADING 1/2</b> - sem limite.
     * </p>
     *
     * @return os produtos ordenados por unidades vendidas (desc.)
     */
    public List<Entrada> produtosMaisVendidos() {
        return produtosMaisVendidos(Integer.MAX_VALUE);
    }

    /**
     * Lista os produtos mais vendidos.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe o número máximo de produtos.
     * </p>
     *
     * @param limite o número máximo de produtos (pelo menos 1)
     * @return os produtos ordenados por unidades vendidas (desc.), depois por código
     * @throws IllegalArgumentException se o limite for menor que 1
     */
    public List<Entrada> produtosMaisVendidos(int limite) {
        List<Entrada> lista = vendasPorProduto();
        Comparator<Entrada> porQuantidade = Comparator.comparingInt(Entrada::quantidade);
        lista.sort(porQuantidade.reversed().thenComparing(Entrada::codigo));
        return cortar(lista, limite);
    }

    /**
     * Lista os produtos menos vendidos, incluindo os que nunca foram vendidos.
     *
     * @param limite o número máximo de produtos (pelo menos 1)
     * @return os produtos ordenados por unidades vendidas (asc.), depois por código
     * @throws IllegalArgumentException se o limite for menor que 1
     */
    public List<Entrada> produtosMenosVendidos(int limite) {
        List<Entrada> lista = vendasPorProduto();
        Comparator<Entrada> porQuantidade = Comparator.comparingInt(Entrada::quantidade);
        lista.sort(porQuantidade.thenComparing(Entrada::codigo));
        return cortar(lista, limite);
    }

    /**
     * Lista os clientes com maior volume de compras. Os consumidores finais
     * (encomendas sem cliente) não aparecem.
     *
     * @param limite o número máximo de clientes (pelo menos 1)
     * @return os clientes ordenados por valor gasto (desc.), depois por nome
     * @throws IllegalArgumentException se o limite for menor que 1
     */
    public List<Entrada> clientesPorVolume(int limite) {
        Map<String, Entrada> mapa = new LinkedHashMap<>();
        for (Encomenda e : pagas()) {
            Cliente c = e.getCliente();
            if (c == null) {
                continue;
            }
            Entrada atual = mapa.getOrDefault(c.getNif(), new Entrada(c.getNif(), c.getNome(), 0, 0.0));
            mapa.put(c.getNif(), new Entrada(atual.codigo(), atual.descricao(),
                    atual.quantidade() + 1, arredondar(atual.valor() + e.getTotal())));
        }
        List<Entrada> lista = new ArrayList<>(mapa.values());
        Comparator<Entrada> porValor = Comparator.comparingDouble(Entrada::valor);
        lista.sort(porValor.reversed().thenComparing(Entrada::descricao));
        return cortar(lista, limite);
    }

    /**
     * Calcula o valor faturado em cada período.
     *
     * @param periodo o tipo de período (dia, semana ou mês)
     * @return o valor faturado por período, ordenado cronologicamente
     *         (ex: "2026-12-01", "2026-S49" ou "2026-12")
     * @throws IllegalArgumentException se o período for {@code null}
     */
    public Map<String, Double> faturacao(Periodo periodo) {
        if (periodo == null) {
            throw new IllegalArgumentException("O período é obrigatório.");
        }
        Map<String, Double> resultado = new TreeMap<>();
        for (Encomenda e : pagas()) {
            resultado.merge(chave(e.getData(), periodo), e.getTotal(), Double::sum);
        }
        resultado.replaceAll((chave, valor) -> arredondar(valor));
        return resultado;
    }

    /**
     * Calcula o valor total faturado.
     *
     * @return a soma de todas as encomendas pagas
     */
    public double faturacaoTotal() {
        double total = 0;
        for (Encomenda e : pagas()) {
            total += e.getTotal();
        }
        return arredondar(total);
    }

    /**
     * Calcula a chave do período a que uma data pertence.
     *
     * @param data    a data
     * @param periodo o tipo de período
     * @return a chave (ordena-se cronologicamente como texto)
     */
    private static String chave(LocalDateTime data, Periodo periodo) {
        return switch (periodo) {
            case DIA -> data.toLocalDate().toString();
            case SEMANA -> String.format("%d-S%02d", data.get(IsoFields.WEEK_BASED_YEAR),
                    data.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
            case MES -> String.format("%d-%02d", data.getYear(), data.getMonthValue());
        };
    }
}
