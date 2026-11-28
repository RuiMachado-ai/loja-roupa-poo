package loja.produto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários da classe abstrata {@link Produto} e da interface
 * {@link Vendavel}. Como {@code Produto} é abstrata, usa-se uma subclasse
 * mínima só para os testes.
 */
class ProdutoTest {

    /** Subclasse mínima de teste. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(String codigo, String tamanho, double preco) {
            super(codigo, "Básica", "Preto", tamanho, preco, Categoria.UNISSEXO,
                    new Colecao("Básicos", 2026, Estacao.TODO_O_ANO));
        }

        @Override
        public String getTipo() {
            return "Teste";
        }

        @Override
        public String[] getTamanhosPermitidos() {
            return new String[] {"S", "M", "L"};
        }
    }

    private Produto produto;

    @BeforeEach
    void criarProduto() {
        produto = new ProdutoTeste("tst-1", "m", 10.0);
    }

    @Test
    void codigoETamanhoFicamEmMaiusculas() {
        assertEquals("TST-1", produto.getCodigo());
        assertEquals("M", produto.getTamanho());
    }

    @Test
    void precoFinalIncluiIva() {
        assertEquals(12.30, produto.calcularPrecoFinal(), 0.001);
    }

    @Test
    void precoFinalComQuantidadeOverloading() {
        assertEquals(36.90, produto.calcularPrecoFinal(3), 0.001);
    }

    @Test
    void quantidadeInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> produto.calcularPrecoFinal(0));
    }

    @Test
    void tamanhoNaoPermitidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> produto.setTamanho("XXL"));
    }

    @Test
    void precoNegativoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new ProdutoTeste("X", "S", -5));
    }

    @Test
    void produtosComMesmoCodigoSaoIguais() {
        assertEquals(produto, new ProdutoTeste("TST-1", "L", 99.0));
    }

    @Test
    void estacaoVemDaColecao() {
        assertEquals(Estacao.TODO_O_ANO, produto.getEstacao());
    }

    @Test
    void descricaoDeVenda() {
        assertEquals("Teste Básica Preto (Tamanho: M)", produto.obterDescricaoVenda());
    }
}
