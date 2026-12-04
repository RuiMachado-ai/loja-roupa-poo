package loja.venda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

class LinhaEncomendaTest {

    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste(String codigo, double preco) {
            super(codigo, "Camisola Teste", "Preto", "M", preco, Categoria.UNISSEXO,
                    new Colecao("Inverno", 2026, Estacao.INVERNO));
        }

        @Override
        public String getTipo() {
            return "Camisola";
        }

        @Override
        public String[] getTamanhosPermitidos() {
            return new String[] {"S", "M", "L"};
        }
    }

    @Test
    void deveCriarLinhaComPrecoComIva() {
        Produto produto = new ProdutoTeste("C01", 10.0);
        LinhaEncomenda linha = new LinhaEncomenda(produto, 2);

        assertEquals(produto, linha.getProduto());
        assertEquals(2, linha.getQuantidade());
        assertEquals(12.30, linha.getPrecoUnitario(), 0.001);
        assertEquals(24.60, linha.getSubtotal(), 0.001);
    }

    @Test
    void deveSomarQuantidadeCorretamente() {
        Produto produto = new ProdutoTeste("C02", 10.0);
        LinhaEncomenda linha = new LinhaEncomenda(produto, 1);

        linha.adicionarQuantidade(3);

        assertEquals(4, linha.getQuantidade());
        assertEquals(49.20, linha.getSubtotal(), 0.001);
    }

    @Test
    void deveAplicarDescontoUnitarioValido() {
        Produto produto = new ProdutoTeste("C03", 10.0);
        LinhaEncomenda linha = new LinhaEncomenda(produto, 2);

        linha.setDescontoUnitario(2.30);

        assertEquals(2.30, linha.getDescontoUnitario(), 0.001);
        assertEquals(20.00, linha.getSubtotal(), 0.001);
    }

    @Test
    void deveRejeitarProdutoNuloOuQuantidadeInvalida() {
        Produto produto = new ProdutoTeste("C04", 10.0);

        assertThrows(IllegalArgumentException.class, () -> new LinhaEncomenda(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new LinhaEncomenda(produto, 0));
        assertThrows(IllegalArgumentException.class, () -> new LinhaEncomenda(produto, -2));
    }

    @Test
    void deveRejeitarDescontoForaDoIntervalo() {
        Produto produto = new ProdutoTeste("C05", 10.0);
        LinhaEncomenda linha = new LinhaEncomenda(produto, 1);

        assertThrows(IllegalArgumentException.class, () -> linha.setDescontoUnitario(-0.50));
        assertThrows(IllegalArgumentException.class, () -> linha.setDescontoUnitario(50.0));
    }

    @Test
    void toStringDeveConterQuantidadeESubtotal() {
        Produto produto = new ProdutoTeste("C06", 10.0);
        LinhaEncomenda linha = new LinhaEncomenda(produto, 1);

        String texto = linha.toString();

        assertTrue(texto.contains("1 x"));
        assertTrue(texto.contains("12,30€") || texto.contains("12.30€"));
    }
}
