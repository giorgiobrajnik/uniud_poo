package it.uniud.tda.robomail;

import java.util.Objects;

/**
 * Missione: rappresentare un indirizzo email immutabile e il suo stato di
 * verifica.
 *
 * @param value indirizzo
 * @param verified true se il recapito è stato verificato
 */
public record EmailAddress(String value, boolean verified) {
    /**
     * Valida e normalizza l'indirizzo.
     *
     * @throws IllegalArgumentException se value non ha una forma email minima
     * @post value non è vuoto e contiene testo prima e dopo {@code @}.
     */
    public EmailAddress {
        Objects.requireNonNull(value, "value");
        value = value.trim().toLowerCase();
        int at = value.indexOf('@');
        if (at <= 0 || at == value.length() - 1) {
            throw new IllegalArgumentException("Indirizzo email non valido: " + value);
        }
    }

    /** @return true se il recapito è verificato; @post This è invariato. */
    public boolean isVerified() {
        return verified;
    }

    /** @return l'indirizzo; @post This è invariato. */
    @Override
    public String toString() {
        return value;
    }
}
