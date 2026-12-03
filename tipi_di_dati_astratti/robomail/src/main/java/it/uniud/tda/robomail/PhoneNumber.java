package it.uniud.tda.robomail;

import java.util.Objects;

/**
 * Missione: rappresentare un numero telefonico immutabile e la sua natura
 * mobile o fissa.
 *
 * @param value numero in forma visualizzabile
 * @param mobile true se il numero è mobile
 */
public record PhoneNumber(String value, boolean mobile) {
    /**
     * Valida e normalizza il numero.
     *
     * @throws IllegalArgumentException se value è vuoto
     * @post value è privo di spazi esterni e non è vuoto.
     */
    public PhoneNumber {
        Objects.requireNonNull(value, "value");
        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Numero telefonico vuoto");
        }
    }

    /** @return true se il numero è mobile; @post This è invariato. */
    public boolean isMobile() {
        return mobile;
    }

    /** @return il numero; @post This è invariato. */
    @Override
    public String toString() {
        return value;
    }
}
