package loja.venda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import loja.cliente.Cliente;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários de {@link Encomenda}, {@link LinhaEncomenda} e
 * {@link EstadoEncomenda}.
 */
class EncomendaTest {

    /** Produto mínimo só para os testes. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(String codigo, double preco) {
            super(codigo, "Teste", "Preto", "M", preco, Categoria.UNISSEXO,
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

    /** 10€ sem IVA, 12,30€ com IVA. */
    private final Produto p10 = new ProdutoTeste("P10", 10.0);

    /** 20€ sem IVA, 24,60€ com IVA. */
    private final Produto p20 = new ProdutoTeste("P20", 20.0);

    private Encomenda encomenda;

    @BeforeEach
    void criarEncomenda() {
        encomenda = new Encomenda(1, new Cliente("Ana", "123456789"));
    }

    @Test
    void novaEncomendaEstaCriadaEVazia() {
        assertEquals(EstadoEncomenda.CRIADA, encomenda.getEstado());
        assertEquals(0, encomenda.getTotal(), 0.001);
    }

    @Test
    void totalSomaAsLinhas() {
        encomenda.adicionarLinha(p10, 2);
        encomenda.adicionarLinha(p20, 1);
        assertEquals(49.20, encomenda.getTotal(), 0.001);
        assertEquals(3, encomenda.getQuantidadeTotal());
    }

    @Test
    void mesmoProdutoSomaQuantidade() {
        encomenda.adicionarLinha(p10, 1);
        encomenda.adicionarLinha(p10, 2);
        assertEquals(1, encomenda.getLinhas().size());
        assertEquals(3, encomenda.getLinhas().get(0).getQuantidade());
    }

    @Test
    void adicionarLinhaComDescontoOverloading() {
        LinhaEncomenda linha = new LinhaEncomenda(p10, 2);
        linha.setDescontoUnitario(2.30);
        encomenda.adicionarLinha(linha);
        assertEquals(20.00, encomenda.getTotal(), 0.001);
    }

    @Test
    void precoFicaGuardadoMesmoQueOProdutoMude() {
        Produto p = new ProdutoTeste("X", 10.0);
        encomenda.adicionarLinha(p, 1);
        p.setPrecoBase(50.0);
        assertEquals(12.30, encomenda.getTotal(), 0.001);
    }

    @Test
    void removerLinha() {
        encomenda.adicionarLinha(p10, 1);
        assertTrue(encomenda.removerLinha("p10"));
        assertFalse(encomenda.removerLinha("NAO-EXISTE"));
    }

    @Test
    void fluxoCompletoDeEstados() {
        encomenda.adicionarLinha(p10, 1);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        encomenda.mudarEstado(EstadoEncomenda.EM_PREPARACAO);
        encomenda.mudarEstado(EstadoEncomenda.ENVIADA);
        encomenda.mudarEstado(EstadoEncomenda.ENTREGUE);
        assertEquals(EstadoEncomenda.ENTREGUE, encomenda.getEstado());
    }

    @Test
    void naoPodeSaltarEstados() {
        encomenda.adicionarLinha(p10, 1);
        assertThrows(IllegalStateException.class,
                () -> encomenda.mudarEstado(EstadoEncomenda.ENTREGUE));
    }

    @Test
    void naoPodePagarEncomendaVazia() {
        assertThrows(IllegalStateException.class,
                () -> encomenda.mudarEstado(EstadoEncomenda.PAGA));
    }

    @Test
    void naoPodeAlterarDepoisDePaga() {
        encomenda.adicionarLinha(p10, 1);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        assertThrows(IllegalStateException.class, () -> encomenda.adicionarLinha(p20, 1));
    }

    @Test
    void quantidadeInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> encomenda.adicionarLinha(p10, 0));
    }

    @Test
    void estaPagaSoDepoisDePagar() {
        assertFalse(EstadoEncomenda.CRIADA.estaPaga());
        assertFalse(EstadoEncomenda.CANCELADA.estaPaga());
        assertTrue(EstadoEncomenda.PAGA.estaPaga());
        assertTrue(EstadoEncomenda.ENTREGUE.estaPaga());
    }
}
