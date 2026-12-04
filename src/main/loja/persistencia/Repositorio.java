package loja.persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Guarda e carrega os dados da loja num ficheiro.
 * <p>
 * Usa apenas {@link File} e {@code ObjectStreams} (serialização Java), como
 * pede o enunciado. Ao guardar, escreve primeiro num ficheiro temporário e só
 * depois substitui o ficheiro final, para que uma falha a meio não estrague os
 * dados que já existiam.
 * </p>
 *
 * @author Rui Machado
 * @version 1.1
 * @since 2026
 * @see DadosLoja
 */
public class Repositorio {

    /** Ficheiro onde os dados são guardados. */
    private final File ficheiro;

    /**
     * Cria um repositório que usa o ficheiro dado.
     * <p>
     * <b>OVERLOADING 1/2</b> (construtor) - recebe um {@link File}.
     * </p>
     *
     * @param ficheiro o ficheiro de dados
     * @throws IllegalArgumentException se o ficheiro for {@code null}
     */
    public Repositorio(File ficheiro) {
        if (ficheiro == null) {
            throw new IllegalArgumentException("O ficheiro é obrigatório.");
        }
        this.ficheiro = ficheiro;
    }

    /**
     * Cria um repositório que usa o caminho dado.
     * <p>
     * <b>OVERLOADING 2/2</b> (construtor) - recebe o caminho em texto.
     * </p>
     *
     * @param caminho o caminho do ficheiro de dados (ex: "dados/loja.dat")
     * @throws IllegalArgumentException se o caminho for vazio
     */
    public Repositorio(String caminho) {
        this(criarFicheiro(caminho));
    }

    /**
     * Cria o {@link File} a partir de um caminho, validando-o.
     *
     * @param caminho o caminho
     * @return o ficheiro
     * @throws IllegalArgumentException se o caminho for nulo ou vazio
     */
    private static File criarFicheiro(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            throw new IllegalArgumentException("O caminho do ficheiro é obrigatório.");
        }
        return new File(caminho.trim());
    }

    /**
     * Obtém o ficheiro de dados.
     *
     * @return o ficheiro usado por este repositório
     */
    public File getFicheiro() {
        return ficheiro;
    }

    /**
     * Verifica se já existe um ficheiro de dados.
     *
     * @return {@code true} se o ficheiro existir
     */
    public boolean existe() {
        return ficheiro.isFile();
    }

    /**
     * Guarda os dados no ficheiro, criando a pasta se for preciso.
     *
     * @param dados os dados a guardar
     * @throws IOException se não for possível escrever o ficheiro
     * @throws IllegalArgumentException se os dados forem {@code null}
     */
    public void guardar(DadosLoja dados) throws IOException {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados são obrigatórios.");
        }
        File pasta = ficheiro.getAbsoluteFile().getParentFile();
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta " + pasta);
        }
        File temporario = new File(ficheiro.getPath() + ".tmp");
        // O FileOutputStream é um recurso à parte: assim fecha sempre, mesmo que
        // a criação do ObjectOutputStream falhe.
        try (FileOutputStream ficheiroSaida = new FileOutputStream(temporario);
                ObjectOutputStream out = new ObjectOutputStream(
                        new BufferedOutputStream(ficheiroSaida))) {
            out.writeObject(dados);
        }
        if (ficheiro.exists() && !ficheiro.delete()) {
            throw new IOException("Não foi possível substituir " + ficheiro);
        }
        if (!temporario.renameTo(ficheiro)) {
            throw new IOException("Não foi possível gravar " + ficheiro);
        }
    }

    /**
     * Carrega os dados do ficheiro. Se o ficheiro ainda não existir, devolve
     * dados vazios (primeira vez que a aplicação corre).
     *
     * @return os dados carregados, ou dados vazios se não houver ficheiro
     * @throws IOException se o ficheiro existir mas não puder ser lido ou estiver
     *                     estragado
     */
    public DadosLoja carregar() throws IOException {
        if (!existe()) {
            return new DadosLoja();
        }
        // O ObjectInputStream lê o cabeçalho logo no construtor e lança exceção se
        // o ficheiro estiver estragado. Com o FileInputStream como recurso à parte,
        // o ficheiro fica sempre fechado (importante no Windows).
        try (FileInputStream ficheiroEntrada = new FileInputStream(ficheiro);
                ObjectInputStream in = new ObjectInputStream(
                        new BufferedInputStream(ficheiroEntrada))) {
            Object lido = in.readObject();
            if (lido instanceof DadosLoja dados) {
                return dados;
            }
            throw new IOException("O ficheiro não tem dados da loja.");
        } catch (ClassNotFoundException e) {
            throw new IOException("Ficheiro incompatível: " + e.getMessage(), e);
        }
    }
}
