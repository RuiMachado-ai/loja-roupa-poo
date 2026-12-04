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

class TalaoTest {

    private static class ProdutoTeste extends Produto {
        private static final long serialVersionUID = 1L;

        ProdutoTeste() {
            super("T-10", "Camisola Básica", "Branco", "M", 20.0, Categoria.UNISSEXO,
                    new Colecao("Verao", 2026, Estacao.VERAO));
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

    private Encomenda criarEncomendaPaga(Cliente cliente) {
        Encomenda encomenda = new Encomenda(10, cliente, LocalDateTime.now());
        encomenda.adicionarLinha(new ProdutoTeste(), 1);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        return encomenda;
    }

    @Test
    void deveRetornarSerieETipoDeTalao() {
        Talao talao = new Talao(3, criarEncomendaPaga(null));

        assertEquals("TL", talao.getSerie());
        assertEquals("Talão", talao.getTipoDocumento());
    }

    @Test
    void deveMostrarConsumidorFinalQuandoNaoHaCliente() {
        Talao talao = new Talao(4, criarEncomendaPaga(null));

        assertTrue(talao.gerarTexto().contains("Consumidor final"));
    }

    @Test
    void deveMostrarNifQuandoClienteEstaIdentificado() {
        Cliente cliente = new Cliente("Bruno", "987654321");
        Talao talao = new Talao(5, criarEncomendaPaga(cliente));

        assertTrue(talao.gerarTexto().contains("NIF: 987654321"));
    }

    @Test
    void deveLancarExcecaoSeEncomendaNaoEstiverPaga() {
        Encomenda porPagar = new Encomenda(11, null, LocalDateTime.now());

        assertThrows(IllegalArgumentException.class, () -> new Talao(6, porPagar));
    }
}
