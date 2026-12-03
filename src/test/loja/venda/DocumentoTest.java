package loja.venda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import loja.cliente.Cliente;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;

/**
 * Testes unitários de {@link Documento}, {@link Fatura} e {@link Talao}.
 */
class DocumentoTest {

    /** Produto mínimo: 100€ sem IVA, 123€ com IVA. */
    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste() {
            super("T-1", "Teste", "Preto", "M", 100.0, Categoria.UNISSEXO,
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

    private static final LocalDateTime DATA = LocalDateTime.of(2026, 12, 5, 15, 30);

    private Encomenda encomendaPaga(Cliente cliente) {
        Encomenda e = new Encomenda(1, cliente, DATA);
        e.adicionarLinha(new ProdutoTeste(), 1);
        e.mudarEstado(EstadoEncomenda.PAGA);
        return e;
    }

    @Test
    void numeroDoDocumentoTemSerieEAno() {
        Fatura f = new Fatura(7, encomendaPaga(new Cliente("Ana", "123456789")), DATA);
        assertEquals("FT 2026/7", f.getNumeroDocumento());
    }

    @Test
    void faturaDiscriminaOIva() {
        Fatura f = new Fatura(1, encomendaPaga(new Cliente("Ana", "123456789")), DATA);
        assertEquals(123.00, f.getTotal(), 0.001);
        assertEquals(100.00, f.getValorSemIva(), 0.001);
        assertEquals(23.00, f.getValorIva(), 0.001);
    }

    @Test
    void faturaMostraNifEIvaNoTexto() {
        String texto = new Fatura(1, encomendaPaga(new Cliente("Ana", "123456789")), DATA)
                .gerarTexto();
        assertTrue(texto.contains("NIF: 123456789"));
        assertTrue(texto.contains("IVA (23%)"));
        assertTrue(texto.contains("Obrigado pela preferência!"));
    }

    @Test
    void faturaSemClienteLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Fatura(1, encomendaPaga(null)));
    }

    @Test
    void talaoAceitaConsumidorFinal() {
        Talao t = new Talao(1, encomendaPaga(null));
        assertTrue(t.gerarTexto().contains("Consumidor final"));
        assertTrue(t.getNumeroDocumento().startsWith("TL "));
    }

    @Test
    void naoEmiteDocumentoDeEncomendaPorPagar() {
        Encomenda porPagar = new Encomenda(2, null);
        assertThrows(IllegalArgumentException.class, () -> new Talao(1, porPagar));
    }

    @Test
    void polimorfismoComAInterface() {
        Imprimivel[] documentos = {
            new Fatura(1, encomendaPaga(new Cliente("Ana", "123456789")), DATA),
            new Talao(1, encomendaPaga(null))
        };
        for (Imprimivel d : documentos) {
            assertTrue(d.gerarTexto().contains("TOTAL:"));
        }
    }
}
