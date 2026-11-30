package loja.cliente;

import java.io.Serializable;
import java.util.Objects;

/**
 * Morada de um cliente (para faturação e entregas).
 * <p>
 * É imutável: para mudar a morada cria-se uma nova.
 * </p>
 *
 * @author Rui Machado
 * @version 1.0
 * @since 2026
 */
public class Morada implements Serializable {

    /** Identificador de versão para serialização. */
    private static final long serialVersionUID = 1L;

    /** Rua, número e andar. */
    private final String rua;

    /** Código postal no formato 1234-567. */
    private final String codigoPostal;

    /** Localidade. */
    private final String localidade;

    /**
     * Cria uma morada.
     *
     * @param rua          rua, número e andar (obrigatório)
     * @param codigoPostal código postal no formato 1234-567
     * @param localidade   localidade (obrigatório)
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public Morada(String rua, String codigoPostal, String localidade) {
        if (rua == null || rua.isBlank()) {
            throw new IllegalArgumentException("A rua é obrigatória.");
        }
        if (codigoPostal == null || !codigoPostal.trim().matches("\\d{4}-\\d{3}")) {
            throw new IllegalArgumentException("Código postal inválido (formato 1234-567).");
        }
        if (localidade == null || localidade.isBlank()) {
            throw new IllegalArgumentException("A localidade é obrigatória.");
        }
        this.rua = rua.trim();
        this.codigoPostal = codigoPostal.trim();
        this.localidade = localidade.trim();
    }

    /**
     * Obtém a rua.
     *
     * @return a rua, número e andar
     */
    public String getRua() {
        return rua;
    }

    /**
     * Obtém o código postal.
     *
     * @return o código postal no formato 1234-567
     */
    public String getCodigoPostal() {
        return codigoPostal;
    }

    /**
     * Obtém a localidade.
     *
     * @return a localidade
     */
    public String getLocalidade() {
        return localidade;
    }

    /**
     * <b>OVERRIDING</b> - duas moradas são iguais se tiverem a mesma rua
     * (ignorando maiúsculas) e o mesmo código postal.
     *
     * @param o objeto a comparar
     * @return {@code true} se forem a mesma morada
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Morada)) {
            return false;
        }
        Morada outra = (Morada) o;
        return rua.equalsIgnoreCase(outra.rua) && codigoPostal.equals(outra.codigoPostal);
    }

    /**
     * <b>OVERRIDING</b> - coerente com {@link #equals(Object)}.
     *
     * @return o código de dispersão
     */
    @Override
    public int hashCode() {
        return Objects.hash(rua.toLowerCase(), codigoPostal);
    }

    /**
     * <b>OVERRIDING</b> - morada numa só linha.
     *
     * @return texto no formato "Rua, 1234-567 Localidade"
     */
    @Override
    public String toString() {
        return String.format("%s, %s %s", rua, codigoPostal, localidade);
    }
}