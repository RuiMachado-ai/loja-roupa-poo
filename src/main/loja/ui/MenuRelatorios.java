package loja.ui;

import java.util.List;
import java.util.Map;

import loja.persistencia.DadosLoja;
import loja.relatorio.Relatorios;
import loja.relatorio.Relatorios.Entrada;
import loja.relatorio.Relatorios.Periodo;

/**
 * Menu de relatórios em modo texto: produtos mais e menos vendidos, clientes
 * com maior volume de compras e faturação por dia, semana ou mês.
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Relatorios
 */
public class MenuRelatorios {

    /** Número de linhas mostradas em cada ranking. */
    private static final int LIMITE = 10;

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Dados da loja. */
    private final DadosLoja dados;

    /**
     * Cria o menu de relatórios.
     *
     * @param consola consola de onde se leem as opções
     * @param dados   os dados da loja
     */
    public MenuRelatorios(Consola consola, DadosLoja dados) {
        this.consola = consola;
        this.dados = dados;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Relatórios");
            System.out.println("1. Produtos mais vendidos");
            System.out.println("2. Produtos menos vendidos");
            System.out.println("3. Clientes com maior volume de compras");
            System.out.println("4. Faturação por dia");
            System.out.println("5. Faturação por semana");
            System.out.println("6. Faturação por mês");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 6);
            Relatorios relatorios = new Relatorios(dados.getEncomendas(), dados.getProdutos());
            switch (opcao) {
                case 1 -> mostrarProdutos("Produtos mais vendidos",
                        relatorios.produtosMaisVendidos(LIMITE));
                case 2 -> mostrarProdutos("Produtos menos vendidos",
                        relatorios.produtosMenosVendidos(LIMITE));
                case 3 -> mostrarClientes(relatorios.clientesPorVolume(LIMITE));
                case 4 -> mostrarFaturacao(relatorios, Periodo.DIA);
                case 5 -> mostrarFaturacao(relatorios, Periodo.SEMANA);
                case 6 -> mostrarFaturacao(relatorios, Periodo.MES);
                default -> { }
            }
        } while (opcao != 0);
    }

    /**
     * Mostra um ranking de produtos.
     *
     * @param titulo o título do ranking
     * @param lista  os produtos já ordenados
     */
    private void mostrarProdutos(String titulo, List<Entrada> lista) {
        System.out.println(titulo + ":");
        if (lista.isEmpty()) {
            System.out.println("Ainda não há produtos.");
            return;
        }
        int posicao = 1;
        for (Entrada e : lista) {
            System.out.printf("%2d. %-10s %-32.32s %5d un. %10.2f€%n", posicao++, e.codigo(),
                    e.descricao(), e.quantidade(), e.valor());
        }
    }

    /**
     * Mostra o ranking de clientes.
     *
     * @param lista os clientes já ordenados
     */
    private void mostrarClientes(List<Entrada> lista) {
        System.out.println("Clientes com maior volume de compras:");
        if (lista.isEmpty()) {
            System.out.println("Ainda não há compras de clientes.");
            return;
        }
        int posicao = 1;
        for (Entrada e : lista) {
            System.out.printf("%2d. %-10s %-24.24s %3d enc. %10.2f€%n", posicao++, e.codigo(),
                    e.descricao(), e.quantidade(), e.valor());
        }
    }

    /**
     * Mostra a faturação de cada período e o total.
     *
     * @param relatorios os relatórios
     * @param periodo    o tipo de período
     */
    private void mostrarFaturacao(Relatorios relatorios, Periodo periodo) {
        System.out.println("Faturação por " + periodo + ":");
        Map<String, Double> valores = relatorios.faturacao(periodo);
        if (valores.isEmpty()) {
            System.out.println("Ainda não há vendas pagas.");
            return;
        }
        for (Map.Entry<String, Double> linha : valores.entrySet()) {
            System.out.printf("  %-10s %10.2f€%n", linha.getKey(), linha.getValue());
        }
        System.out.printf("  %-10s %10.2f€%n", "TOTAL", relatorios.faturacaoTotal());
    }
}
