package loja.cliente;

import java.io.Serializable;

/**
 * Pessoa registada no sistema da loja.
 * <p>
 * <b>CLASSE ABSTRATA</b> - guarda os dados comuns a qualquer pessoa
 * (nome, NIF, contactos). Não pode ser instanciada diretamente: é a base
 * de {@link Cliente} e pode servir para outros tipos de pessoa no futuro
 * (ex: funcionário).
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Cliente
 */
public abstract class Pessoa implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Nome completo. */
    protected String nome;

    /** Número de Identificação Fiscal (9 dígitos). Não pode mudar. */
    protected final String nif;

    /** Email de contacto (pode ser vazio). */
    protected String email;

    /** Telefone de contacto (pode ser vazio). */
    protected String telefone;

    /**
     * Cria uma pessoa.
     *
     * @param nome     nome completo (obrigatório)
     * @param nif      NIF com 9 dígitos
     * @param email    email de contacto, ou {@code null}/vazio se não tiver
     * @param telefone telefone com 9 dígitos, ou {@code null}/vazio se não tiver
     * @throws IllegalArgumentException se algum dado for inválido
     */
    protected Pessoa(String nome, String nif, String email, String telefone) {
        setNome(nome);
        if (!nifValido(nif)) {
            throw new IllegalArgumentException("NIF inválido: tem de ter 9 dígitos.");
        }
        this.nif = nif.trim();
        setEmail(email);
        setTelefone(telefone);
    }

    /**
     * Verifica se um NIF tem o formato correto (9 dígitos).
     *
     * @param nif o NIF a verificar
     * @return {@code true} se tiver exatamente 9 dígitos
     */
    public static boolean nifValido(String nif) {
        return nif != null && nif.trim().matches("\\d{9}");
    }

    /**
     * Obtém o tipo de pessoa (ex: "Cliente").
     * <p>
     * <b>MÉTODO ABSTRATO</b> - cada subclasse é obrigada a implementar.
     * </p>
     *
     * @return o tipo de pessoa
     */
    public abstract String getTipo();

    /**
     * Obtém o nome.
     *
     * @return o nome completo
     */
    public String getNome() {
        return nome;
    }

    /**
     * Altera o nome.
     *
     * @param nome o novo nome (obrigatório)
     * @throws IllegalArgumentException se o nome for vazio
     */
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    /**
     * Obtém o NIF.
     *
     * @return o NIF com 9 dígitos
     */
    public String getNif() {
        return nif;
    }

    /**
     * Obtém o email.
     *
     * @return o email, ou texto vazio se não tiver
     */
    public String getEmail() {
        return email;
    }

    /**
     * Altera o email.
     *
     * @param email o novo email, ou {@code null}/vazio para não ter
     * @throws IllegalArgumentException se não for vazio e não tiver "@"
     */
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = "";
        } else if (!email.contains("@")) {
            throw new IllegalArgumentException("Email inválido: " + email);
        } else {
            this.email = email.trim();
        }
    }

    /**
     * Obtém o telefone.
     *
     * @return o telefone, ou texto vazio se não tiver
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * Altera o telefone.
     *
     * @param telefone o novo telefone (9 dígitos), ou {@code null}/vazio para não ter
     * @throws IllegalArgumentException se não for vazio e não tiver 9 dígitos
     */
    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            this.telefone = "";
        } else if (!telefone.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("Telefone inválido: tem de ter 9 dígitos.");
        } else {
            this.telefone = telefone.trim();
        }
    }

    /**
     * <b>OVERRIDING</b> - duas pessoas são iguais se tiverem o mesmo NIF.
     *
     * @param o objeto a comparar
     * @return {@code true} se tiverem o mesmo NIF
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pessoa)) {
            return false;
        }
        return nif.equals(((Pessoa) o).nif);
    }

    /**
     * <b>OVERRIDING</b> - coerente com {@link #equals(Object)}.
     *
     * @return o código de dispersão
     */
    @Override
    public int hashCode() {
        return nif.hashCode();
    }

    /**
     * <b>OVERRIDING</b> - representação legível da pessoa.
     *
     * @return texto no formato "Tipo: Nome (NIF 123456789)"
     */
    @Override
    public String toString() {
        return String.format("%s: %s (NIF %s)", getTipo(), nome, nif);
    }
}