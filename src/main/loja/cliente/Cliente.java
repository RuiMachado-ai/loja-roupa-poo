package loja.cliente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente da loja de vestuário.
 * <p>
 * <b>HERANÇA</b> - estende {@link Pessoa} e acrescenta a lista de moradas.
 * Um cliente pode ter várias moradas (casa, trabalho...); a primeira é a
 * morada principal.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 * @see Pessoa
 * @see Morada
 */
public class Cliente extends Pessoa {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Moradas do cliente; a primeira é a principal. */
    private final List<Morada> moradas = new ArrayList<>();

    /**
     * Cria um cliente com todos os dados de contacto.
     *
     * @param nome     nome completo
     * @param nif      NIF com 9 dígitos
     * @param email    email, ou {@code null} se não tiver
     * @param telefone telefone, ou {@code null} se não tiver
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Cliente(String nome, String nif, String email, String telefone) {
        super(nome, nif, email, telefone);
    }

    /**
     * Cria um cliente só com nome e NIF.
     * <p>
     * <b>OVERLOADING</b> (construtor) - versão curta, sem contactos.
     * </p>
     *
     * @param nome nome completo
     * @param nif  NIF com 9 dígitos
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Cliente(String nome, String nif) {
        this(nome, nif, null, null);
    }

    /**
     * <b>OVERRIDING</b> - implementa o método abstrato de {@link Pessoa}.
     *
     * @return "Cliente"
     */
    @Override
    public String getTipo() {
        return "Cliente";
    }

    /**
     * Adiciona uma morada já criada.
     * <p>
     * <b>OVERLOADING 1/2</b> - recebe um objeto {@link Morada}.
     * </p>
     *
     * @param morada a morada a adicionar
     * @return {@code true} se foi adicionada, {@code false} se já existia
     * @throws IllegalArgumentException se a morada for {@code null}
     */
    public boolean adicionarMorada(Morada morada) {
        if (morada == null) {
            throw new IllegalArgumentException("A morada não pode ser nula.");
        }
        if (moradas.contains(morada)) {
            return false;
        }
        return moradas.add(morada);
    }

    /**
     * Cria e adiciona uma morada a partir dos seus dados.
     * <p>
     * <b>OVERLOADING 2/2</b> - recebe os campos separados.
     * </p>
     *
     * @param rua          rua, número e andar
     * @param codigoPostal código postal (1234-567)
     * @param localidade   localidade
     * @return {@code true} se foi adicionada, {@code false} se já existia
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public boolean adicionarMorada(String rua, String codigoPostal, String localidade) {
        return adicionarMorada(new Morada(rua, codigoPostal, localidade));
    }

    /**
     * Remove uma morada.
     *
     * @param morada a morada a remover
     * @return {@code true} se existia e foi removida
     */
    public boolean removerMorada(Morada morada) {
        return moradas.remove(morada);
    }

    /**
     * Obtém as moradas do cliente (só leitura).
     *
     * @return lista não modificável das moradas
     */
    public List<Morada> getMoradas() {
        return Collections.unmodifiableList(moradas);
    }

    /**
     * Obtém a morada principal (a primeira adicionada).
     *
     * @return a morada principal, ou {@code null} se não tiver nenhuma
     */
    public Morada getMoradaPrincipal() {
        return moradas.isEmpty() ? null : moradas.get(0);
    }

    /**
     * <b>OVERRIDING</b> - acrescenta a morada principal ao texto da {@link Pessoa}.
     *
     * @return dados do cliente numa linha
     */
    @Override
    public String toString() {
        Morada principal = getMoradaPrincipal();
        return super.toString() + " | Morada: " + (principal == null ? "-" : principal);
    }
}