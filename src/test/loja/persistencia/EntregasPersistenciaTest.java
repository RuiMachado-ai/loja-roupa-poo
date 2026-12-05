package loja.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import loja.cliente.Cliente;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;
import loja.venda.EstadoEntrega;
import loja.venda.Entrega;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Teste de que as entregas ficam guardadas e continuam ligadas às encomendas.
 */
class EntregasPersistenciaTest {

    @TempDir
    File pasta;

    @Test
    void guardaEntregasLigadasAsEncomendas() throws IOException {
        DadosLoja original = new DadosLoja();
        Cliente ana = new Cliente("Ana Costa", "123456789");
        ana.adicionarMorada("Rua A, 1", "6200-001", "Covilhã");
        Produto produto = new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO));
        Encomenda encomenda = new Encomenda(1, ana);
        encomenda.adicionarLinha(produto, 1);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        Entrega entrega = new Entrega(encomenda, ana.getMoradaPrincipal(), "CTT",
                LocalDate.of(2026, 12, 10));
        entrega.expedir();
        original.getClientes().add(ana);
        original.getProdutos().add(produto);
        original.getEncomendas().add(encomenda);
        original.getEntregas().add(entrega);

        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        repositorio.guardar(original);
        DadosLoja carregado = repositorio.carregar();

        Entrega lida = carregado.procurarEntrega(1);
        assertNotNull(lida);
        assertEquals(EstadoEntrega.EM_TRANSITO, lida.getEstado());
        assertEquals(EstadoEncomenda.ENVIADA, lida.getEncomenda().getEstado());
        assertSame(carregado.getEncomendas().get(0), lida.getEncomenda());
    }
}
