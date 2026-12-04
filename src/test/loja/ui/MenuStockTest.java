package loja.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Scanner;

import loja.persistencia.DadosLoja;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.stock.Armazem;
import loja.stock.LojaFisica;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuStock}, simulando o que o utilizador escreve.
 */
class MenuStockTest {

    private DadosLoja dados;

    @BeforeEach
    void preparar() {
        dados = new DadosLoja();
        dados.getProdutos().add(new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO)));
    }

    /**
     * Corre o menu de stock com as linhas dadas, como se fossem escritas no teclado.
     *
     * @param linhas linhas que o "utilizador" escreve
     */
    private void correr(String... linhas) {
        Consola consola = new Consola(new Scanner(String.join("\n", linhas) + "\n"));
        new MenuStock(consola, dados).executar();
    }

    @Test
    void criaArmazem() {
        correr("1", "1", "ARM-01", "Central", "100", "0");
        assertEquals(1, dados.getLocais().size());
        assertTrue(dados.getLocais().get(0) instanceof Armazem);
        assertEquals("ARM-01", dados.getLocais().get(0).getCodigo());
    }

    @Test
    void naoAceitaCodigoDeLocalRepetido() {
        dados.getLocais().add(new Armazem("ARM-01", "Central", 100));
        correr("1", "1", "arm-01", "0");
        assertEquals(1, dados.getLocais().size());
    }

    @Test
    void entradaDeStockSomaAsUnidades() {
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        dados.getLocais().add(loja);
        correr("3", "LOJA-1", "CAM-1", "10", "0");
        assertEquals(10, loja.getQuantidade("CAM-1"));
    }

    @Test
    void entradaDeProdutoInexistenteNaoAlteraOStock() {
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        dados.getLocais().add(loja);
        correr("3", "LOJA-1", "XXX", "0");
        assertEquals(0, loja.getTotalUnidades());
    }

    @Test
    void saidaSemStockSuficienteMostraErroEMantemOStock() {
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        loja.adicionarStock("CAM-1", 5);
        dados.getLocais().add(loja);
        correr("4", "LOJA-1", "CAM-1", "10", "0");
        assertEquals(5, loja.getQuantidade("CAM-1"));
    }

    @Test
    void transferenciaPassaAsUnidadesParaOutroLocal() {
        Armazem armazem = new Armazem("ARM-01", "Central", 100);
        armazem.adicionarStock("CAM-1", 50);
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        dados.getLocais().add(armazem);
        dados.getLocais().add(loja);
        correr("7", "ARM-01", "LOJA-1", "CAM-1", "20", "0");
        assertEquals(30, armazem.getQuantidade("CAM-1"));
        assertEquals(20, loja.getQuantidade("CAM-1"));
    }

    @Test
    void transferenciaParaArmazemCheioDevolveAsUnidadesAOrigem() {
        LojaFisica loja = new LojaFisica("LOJA-1", "Loja Covilhã", "Covilhã");
        loja.adicionarStock("CAM-1", 10);
        Armazem pequeno = new Armazem("ARM-01", "Pequeno", 5);
        dados.getLocais().add(loja);
        dados.getLocais().add(pequeno);
        correr("7", "LOJA-1", "ARM-01", "CAM-1", "8", "0");
        assertEquals(10, loja.getQuantidade("CAM-1"));
        assertEquals(0, pequeno.getQuantidade("CAM-1"));
    }
}
