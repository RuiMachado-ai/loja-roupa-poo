package loja.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import loja.cliente.Cliente;
import loja.persistencia.DadosLoja;
import loja.produto.Camisola;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.venda.Encomenda;
import loja.venda.EstadoEncomenda;

import org.junit.jupiter.api.Test;

/**
 * Testes unitários do {@link MenuRelatorios}, simulando o que o utilizador escreve.
 */
class MenuRelatoriosTest {

    /**
     * Corre o menu de relatórios e devolve o texto que ele escreveu no ecrã.
     *
     * @param dados  os dados da loja
     * @param linhas linhas que o "utilizador" escreve
     * @return o texto mostrado
     */
    private String correr(DadosLoja dados, String... linhas) {
        Consola consola = new Consola(new Scanner(String.join("\n", linhas) + "\n"));
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            assertDoesNotThrow(() -> new MenuRelatorios(consola, dados).executar());
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private DadosLoja dadosComVenda() {
        DadosLoja dados = new DadosLoja();
        Produto produto = new Camisola("CAM-1", "Básica", "Branco", "M", 20.0,
                Categoria.UNISSEXO, new Colecao("Inverno", 2026, Estacao.INVERNO));
        Cliente ana = new Cliente("Ana Costa", "123456789");
        Encomenda encomenda = new Encomenda(1, ana);
        encomenda.adicionarLinha(produto, 2);
        encomenda.mudarEstado(EstadoEncomenda.PAGA);
        dados.getProdutos().add(produto);
        dados.getClientes().add(ana);
        dados.getEncomendas().add(encomenda);
        return dados;
    }

    @Test
    void percorreTodosOsRelatorios() {
        String texto = correr(dadosComVenda(), "1", "2", "3", "4", "5", "6", "0");
        assertTrue(texto.contains("CAM-1"));
        assertTrue(texto.contains("Ana Costa"));
        assertTrue(texto.contains("TOTAL"));
    }

    @Test
    void semDadosMostraAvisosEmVezDeFalhar() {
        String texto = correr(new DadosLoja(), "1", "2", "3", "4", "5", "6", "0");
        assertTrue(texto.contains("Ainda não há"));
    }

    @Test
    void opcaoInvalidaPedeOutraVez() {
        String texto = correr(dadosComVenda(), "9", "0");
        assertTrue(texto.contains("Escolha um valor entre 0 e 6"));
    }
}
