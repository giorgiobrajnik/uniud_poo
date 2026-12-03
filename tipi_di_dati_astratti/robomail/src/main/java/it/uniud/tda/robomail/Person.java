package it.uniud.tda.robomail;

import java.util.Objects;

/**
 * Missione: rappresentare il profilo di contatto immutabile di una persona,
 * usato per selezionare destinatari e scegliere un recapito.
 *
 * <p>Stato astratto: nome, cognome, età, genere, Stato e recapiti.</p>
 *
 * <p>Invariante di classe: età compresa tra 0 e 150; nome e cognome non
 * vuoti; genere, Stato e recapiti non null.</p>
 */
public final class Person {
    /*
     * RI: 0 <= age <= 150; le stringhe non sono null/blank; gli altri campi
     * non sono null. AF: i campi rappresentano le omonime componenti del
     * profilo astratto.
     */
    private final String givenName;
    private final String familyName;
    private final int age;
    private final Gender gender;
    private final State state;
    private final EmailAddress email;
    private final PhoneNumber phone;
    private final PostalAddress postalAddress;

    /**
     * Crea un profilo di contatto.
     *
     * @throws IllegalArgumentException se un nome è vuoto o l'età non è valida
     * @throws NullPointerException se genere, Stato o un recapito sono null
     * @post Lo stato astratto coincide con gli argomenti normalizzati.
     */
    public Person(String givenName, String familyName, int age,
            Gender gender, State state, EmailAddress email,
            PhoneNumber phone, PostalAddress postalAddress) {
        this.givenName = requireName(givenName, "givenName");
        this.familyName = requireName(familyName, "familyName");
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Età non valida: " + age);
        }
        this.age = age;
        this.gender = Objects.requireNonNull(gender, "gender");
        this.state = Objects.requireNonNull(state, "state");
        this.email = Objects.requireNonNull(email, "email");
        this.phone = Objects.requireNonNull(phone, "phone");
        this.postalAddress = Objects.requireNonNull(postalAddress, "postalAddress");
    }

    /** @return il nome; @post This è invariata. */
    public String givenName() { return givenName; }

    /** @return il cognome; @post This è invariata. */
    public String familyName() { return familyName; }

    /** @return l'età; @post This è invariata. */
    public int age() { return age; }

    /** @return il genere; @post This è invariata. */
    public Gender gender() { return gender; }

    /** @return lo Stato di residenza; @post This è invariata. */
    public State state() { return state; }

    /** @return l'indirizzo email; @post This è invariata. */
    public EmailAddress email() { return email; }

    /** @return il numero telefonico; @post This è invariata. */
    public PhoneNumber phone() { return phone; }

    /** @return l'indirizzo postale; @post This è invariata. */
    public PostalAddress postalAddress() { return postalAddress; }

    /** @return true se e solo se l'età è almeno 18; @post This è invariata. */
    public boolean isAdult() { return age >= 18; }

    /** @return nome e cognome; @post This è invariata. */
    @Override
    public String toString() { return givenName + " " + familyName; }

    /** @return true se i due profili hanno tutte le componenti uguali. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person person)) {
            return false;
        }
        return age == person.age
                && givenName.equals(person.givenName)
                && familyName.equals(person.familyName)
                && gender == person.gender
                && state == person.state
                && email.equals(person.email)
                && phone.equals(person.phone)
                && postalAddress.equals(person.postalAddress);
    }

    /** @return hash coerente con {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(givenName, familyName, age, gender, state,
                email, phone, postalAddress);
    }

    private static String requireName(String value, String name) {
        Objects.requireNonNull(value, name);
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(name + " vuoto");
        }
        return normalized;
    }
}
