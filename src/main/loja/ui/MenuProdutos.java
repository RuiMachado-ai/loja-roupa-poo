package loja.ui;

import java.util.ArrayList;
import java.util.List;

import loja.produto.Calca;
import loja.produto.Camisola;
import loja.produto.Casaco;
import loja.produto.Categoria;
import loja.produto.Colecao;
import loja.produto.Estacao;
import loja.produto.Produto;
import loja.produto.Vestido;

/**
 * Menu de gestão do catálogo de produtos em modo texto.
 * <p>
 * Permite registar peças de qualquer tipo (camisola, calça, vestido, casaco),
 * listá-las, pesquisá-las por código, categoria, coleção e estação, e
 * alterar o preço.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Produto
 * @see Consola
 */
public class MenuProdutos {

    /** Leitura de dados do teclado. */
    private final Consola consola;

    /** Lista de produtos partilhada com o menu principal. */
    private final List<Produto> produtos;

    /**
     * Cria o menu de produtos.
     *
     * @param consola  consola de onde se leem os dados
     * @param produtos lista onde os produtos são guardados
     */
    public MenuProdutos(Consola consola, List<Produto> produtos) {
        this.consola = consola;
        this.produtos = produtos;
    }

    /**
     * Mostra o menu e trata as opções até o utilizador voltar atrás.
     */
    public void executar() {
        int opcao;
        do {
            consola.mostrarTitulo("Produtos");
            System.out.println("1. Novo produto");
            System.out.println("2. Listar produtos");
            System.out.println("3. Procurar por código");
            System.out.println("4. Pesquisar por categoria");
            System.out.println("5. Pesquisar por coleção");
            System.out.println("6. Pesquisar por estação");
            System.out.println("7. Alterar preço");
            System.out.println("0. Voltar");
            opcao = consola.lerInt("Opção: ", 0, 7);
            switch (opcao) {
                case 1 -> novoProduto();
                case 2 -> mostrar(produtos);
                case 3 -> procurarCodigo();
                case 4 -> mostrar(filtrarPorCategoria(escolher("Categoria:", Categoria.values())));
                case 5 -> mostrar(filtrarPorColecao(consola.lerTexto("Nome da coleção: ")));
                case 6 -> mostrar(filtrarPorEstacao(escolher("Estação:", Estacao.values())));
                case 7 -> alterarPreco();
                default -> { }
            }
        } while (opcao != 0);
    }

    /**
     * Procura um produto pelo código (não distingue maiúsculas).
     *
     * @param codigo o código a procurar
     * @return o produto, ou {@code null} se não existir
     */
    public Produto procurarPorCodigo(String codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Filtra os produtos de uma categoria.
     *
     * @param categoria a categoria pretendida
     * @return os produtos dessa categoria
     */
    public List<Produto> filtrarPorCategoria(Categoria categoria) {
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getCategoria() == categoria) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /**
     * Filtra os produtos de uma coleção (não distingue maiúsculas).
     *
     * @param nomeColecao o nome da coleção
     * @return os produtos dessa coleção
     */
    public List<Produto> filtrarPorColecao(String nomeColecao) {
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getColecao().getNome().equalsIgnoreCase(nomeColecao.trim())) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /**
     * Filtra os produtos de uma estação do ano.
     *
     * @param estacao a estação pretendida
     * @return os produtos dessa estação
     */
    public List<Produto> filtrarPorEstacao(Estacao estacao) {
        List<Produto> resultado = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getEstacao() == estacao) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /**
     * Mostra uma lista de produtos, ou um aviso se estiver vazia.
     *
     * @param lista os produtos a mostrar
     */
    private void mostrar(List<Produto> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        for (Produto p : lista) {
            System.out.println(p);
        }
    }

    /**
     * Mostra os valores de uma enumeração e pede ao utilizador que escolha um.
     *
     * @param titulo  texto a mostrar antes da lista
     * @param valores os valores possíveis
     * @param <E>     o tipo da enumeração
     * @return o valor escolhido
     */
    private <E extends Enum<E>> E escolher(String titulo, E[] valores) {
        System.out.println(titulo);
        for (int i = 0; i < valores.length; i++) {
            System.out.println((i + 1) + ". " + valores[i]);
        }
        return valores[consola.lerInt("Opção: ", 1, valores.length) - 1];
    }

    /**
     * Pede um código e mostra o produto correspondente.
     */
    private void procurarCodigo() {
        Produto p = procurarPorCodigo(consola.lerTexto("Código: "));
        System.out.println(p == null ? "Produto não encontrado." : p);
    }

    /**
     * Pede os dados e regista um novo produto do tipo escolhido.
     */
    private void novoProduto() {
        System.out.println("Tipo de peça:");
        System.out.println("1. Camisola");
        System.out.println("2. Calça");
        System.out.println("3. Vestido");
        System.out.println("4. Casaco");
        int tipo = consola.lerInt("Tipo: ", 1, 4);
        String codigo = consola.lerTexto("Código: ");
        if (procurarPorCodigo(codigo) != null) {
            System.out.println("Já existe um produto com esse código.");
            return;
        }
        String nome = consola.lerTexto("Nome: ");
        String cor = consola.lerTexto("Cor: ");
        String tamanho = consola.lerTexto("Tamanho: ");
        double preco = consola.lerDouble("Preço sem IVA (€): ", 0.01);
        Categoria categoria = escolher("Categoria:", Categoria.values());
        String nomeColecao = consola.lerTexto("Nome da coleção: ");
        int ano = consola.lerInt("Ano da coleção: ", 2001, 2100);
        Estacao estacao = escolher("Estação:", Estacao.values());

        String corte = "";
        boolean opcao = false;
        if (tipo == 2) {
            corte = consola.lerTextoOpcional("Corte (opcional, ex: Slim): ");
        } else if (tipo == 3) {
            opcao = consola.lerSimNao("É comprido?");
        } else if (tipo == 4) {
            opcao = consola.lerSimNao("É impermeável?");
        }

        try {
            Colecao colecao = new Colecao(nomeColecao, ano, estacao);
            Produto p = switch (tipo) {
                case 1 -> new Camisola(codigo, nome, cor, tamanho, preco, categoria, colecao);
                case 2 -> new Calca(codigo, nome, cor, tamanho, preco, categoria, colecao, corte);
                case 3 -> new Vestido(codigo, nome, cor, tamanho, preco, categoria, colecao, opcao);
                default -> new Casaco(codigo, nome, cor, tamanho, preco, categoria, colecao, opcao);
            };
            produtos.add(p);
            System.out.println("Produto registado: " + p);
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        }
    }

    /**
     * Pede um código e um novo preço e altera o produto.
     */
    private void alterarPreco() {
        Produto p = procurarPorCodigo(consola.lerTexto("Código: "));
        if (p == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        p.setPrecoBase(consola.lerDouble("Novo preço sem IVA (€): ", 0.01));
        System.out.println("Preço atualizado: " + p);
    }
}
