package loja.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import loja.cliente.Cliente;
import loja.cliente.NivelFidelizacao;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.stock.LojaFisica;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;
import loja.venda.Fatura;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Testes unitários do {@link Repositorio} e do {@link DadosLoja}.
 */
class RepositorioTest {

    @TempDir
    File pasta;

    /**
     * Cria dados de exemplo com um cliente e uma camisola.
     *
     * @return os dados de exemplo
     */
    private DadosLoja dadosExemplo() {
        DadosLoja dados = new DadosLoja();
        Cliente ana = new Cliente("Ana Costa", "123456789", "ana@mail.pt", "912345678");
        ana.adicionarMorada("Rua A, 1", "6200-001", "Covilhã");
        ana.adicionarPontos(600);
        dados.getClientes().add(ana);
        dados.getProdutos().add(new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO)));
        return dados;
    }

    @Test
    void semFicheiroDevolveDadosVazios() throws IOException {
        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        assertFalse(repositorio.existe());
        assertTrue(repositorio.carregar().estaVazio());
    }

    @Test
    void guardaECarregaOsMesmosDados() throws IOException {
        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        DadosLoja original = dadosExemplo();
        repositorio.guardar(original);
        assertTrue(repositorio.existe());

        DadosLoja carregado = repositorio.carregar();
        assertNotSame(original, carregado);
        assertEquals(1, carregado.getClientes().size());
        Cliente cliente = carregado.getClientes().get(0);
        assertEquals("Ana Costa", cliente.getNome());
        assertEquals(1, cliente.getMoradas().size());
        assertEquals(600, cliente.getPontos());
        assertEquals(NivelFidelizacao.PRATA, cliente.getNivel());

        assertEquals(1, carregado.getProdutos().size());
        Produto produto = carregado.getProdutos().get(0);
        assertTrue(produto instanceof Camisola);
        assertEquals(25.00, produto.calcularPrecoFinal(), 0.001);
    }

    @Test
    void guardaStockEncomendasEDocumentos() throws IOException {
        DadosLoja original = dadosExemplo();
        Produto produto = original.getProdutos().get(0);
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        loja.adicionarStock(produto, 7);
        original.getLocais().add(loja);
        Encomenda encomenda = new Encomenda(1, original.getClientes().get(0));
        encomenda.adicionarLinha(produto, 2);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        original.getEncomendas().add(encomenda);
        original.getDocumentos().add(new Fatura(1, encomenda));

        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        repositorio.guardar(original);
        DadosLoja carregado = repositorio.carregar();

        assertEquals(7, carregado.getLocais().get(0).getQuantidade("CAM-1"));
        Encomenda lida = carregado.getEncomendas().get(0);
        assertEquals(EstadoEncomenda.PAGA, lida.getEstado());
        assertEquals(2, lida.getQuantidadeTotal());
        assertSame(lida, carregado.getDocumentos().get(0).getEncomenda());
        assertEquals(2, carregado.proximoNumeroEncomenda());
    }

    @Test
    void criaAPastaSeNaoExistir() throws IOException {
        File ficheiro = new File(new File(pasta, "dados"), "loja.dat");
        Repositorio repositorio = new Repositorio(ficheiro.getPath());
        repositorio.guardar(dadosExemplo());
        assertTrue(ficheiro.isFile());
    }

    @Test
    void guardarDeNovoSubstituiOFicheiroAnterior() throws IOException {
        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        DadosLoja dados = dadosExemplo();
        repositorio.guardar(dados);
        dados.getClientes().add(new Cliente("Rui", "987654321"));
        repositorio.guardar(dados);
        assertEquals(2, repositorio.carregar().getClientes().size());
        assertFalse(new File(pasta, "loja.dat.tmp").exists());
    }

    @Test
    void ficheiroEstragadoLancaIOException() throws IOException {
        File ficheiro = new File(pasta, "loja.dat");
        try (FileOutputStream out = new FileOutputStream(ficheiro)) {
            out.write("isto nao e um ficheiro de dados".getBytes());
        }
        Repositorio repositorio = new Repositorio(ficheiro);
        assertThrows(IOException.class, repositorio::carregar);
    }

    @Test
    void argumentosInvalidosLancamExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Repositorio((File) null));
        assertThrows(IllegalArgumentException.class, () -> new Repositorio("  "));
        Repositorio repositorio = new Repositorio(new File(pasta, "loja.dat"));
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(null));
    }
}
