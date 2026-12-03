package loja.campanha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import loja.cliente.Cliente;
import loja.cliente.NivelFidelizacao;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários das subclasses de {@link Campanha}.
 */
class TiposCampanhaTest {

    /** Produto mínimo: preço base 100€, com IVA 123€. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(Categoria categoria) {
            super("T-1", "Teste", "Preto", "M", 100.0, categoria,
                    new Colecao("Teste", 2026, Estacao.TODO_O_ANO));
        }

        @Override
        public String getTipo() {
            return "Teste";
        }

        @Override
        public String[] getTamanhosPermitidos() {
            return new String[] {"M"};
        }
    }

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 12, 31);

    private final Produto mulher = new ProdutoTeste(Categoria.MULHER);
    private final Produto homem = new ProdutoTeste(Categoria.HOMEM);

    @Test
    void percentualDescontaEmTudo() {
        Campanha c = new CampanhaPercentual("BF", "Black Friday", INICIO, FIM, 20);
        assertEquals(24.60, c.calcularDesconto(homem, null), 0.001);
        assertEquals(24.60, c.calcularDesconto(mulher, null), 0.001);
    }

    @Test
    void categoriaSoDescontaNaCategoria() {
        Campanha c = new CampanhaCategoria("M30", "Mulher -30%", INICIO, FIM,
                Categoria.MULHER, 30);
        assertEquals(36.90, c.calcularDesconto(mulher, null), 0.001);
        assertEquals(0, c.calcularDesconto(homem, null), 0.001);
    }

    @Test
    void fidelizacaoDependeDoNivelDoCliente() {
        Campanha c = new CampanhaFidelizacao("FID", "Clientes fiéis", INICIO, FIM,
                NivelFidelizacao.PRATA);
        Cliente bronze = new Cliente("Ana", "111111111");
        Cliente prata = new Cliente("Rui", "222222222");
        prata.adicionarPontos(500);
        Cliente ouro = new Cliente("Eva", "333333333");
        ouro.adicionarPontos(2000);

        assertEquals(0, c.calcularDesconto(homem, null), 0.001);
        assertEquals(0, c.calcularDesconto(homem, bronze), 0.001);
        assertEquals(6.15, c.calcularDesconto(homem, prata), 0.001);
        assertEquals(12.30, c.calcularDesconto(homem, ouro), 0.001);
    }

    @Test
    void polimorfismoNaListaDeCampanhas() {
        List<Campanha> campanhas = List.of(
                new CampanhaPercentual("A", "A", INICIO, FIM, 10),
                new CampanhaCategoria("B", "B", INICIO, FIM, Categoria.HOMEM, 50));
        double total = 0;
        for (Campanha c : campanhas) {
            total += c.calcularDesconto(homem, null);
        }
        assertEquals(12.30 + 61.50, total, 0.001);
    }

    @Test
    void percentagemInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new CampanhaPercentual("X", "X", INICIO, FIM, 150));
        assertThrows(IllegalArgumentException.class,
                () -> new CampanhaPercentual("X", "X", INICIO, FIM, 0));
    }

    @Test
    void descricaoDasRegras() {
        assertEquals("20% em tudo",
                new CampanhaPercentual("A", "A", INICIO, FIM, 20).getDescricaoRegra());
        assertEquals("30% em Criança",
                new CampanhaCategoria("B", "B", INICIO, FIM, Categoria.CRIANCA, 30)
                        .getDescricaoRegra());
    }
}
