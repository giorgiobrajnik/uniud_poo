package it.uniud.tda.robomail;

import java.util.Objects;

/** Missione: rappresentare un indirizzo postale immutabile. */
public record PostalAddress(String value) {
    /**
     * Valida e normalizza l'indirizzo.
     *
     * @throws IllegalArgumentException se value è vuoto
     * @post value è privo di spazi esterni e non è vuoto.
     */
    public PostalAddress {
        Objects.requireNonNull(value, "value");
        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Indirizzo postale vuoto");
        }
    }

    /** @return l'indirizzo; @post This è invariato. */
    @Override
    public String toString() {
        return value;
    }
}
