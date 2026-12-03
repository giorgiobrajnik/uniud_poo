package it.uniud.tda.robomail;

import java.util.List;

/** Dati condivisi dai main, per rendere confrontabili i risultati. */
public final class ExampleData {
    private ExampleData() { }

    /** @return una rubrica nuova con adulti, minori e Stati differenti. */
    public static PeopleDirectory directory() {
        return PeopleDirectory.of(List.of(
                person("Anna", "Rossi", 32, Gender.FEMALE, State.TX,
                        "anna@example.com", true, "+1-512-555-0101", true),
                person("Luca", "Bianchi", 17, Gender.MALE, State.KS,
                        "luca@example.com", true, "+1-785-555-0102", true),
                person("Maya", "Chen", 19, Gender.NON_BINARY, State.TX,
                        "maya@example.com", false, "+1-512-555-0103", true),
                person("Sara", "Verdi", 15, Gender.FEMALE, State.CA,
                        "sara@example.com", false, "+1-415-555-0104", false),
                person("Paolo", "Neri", 45, Gender.MALE, State.NY,
                        "paolo@example.com", true, "+1-212-555-0105", false)));
    }

    private static Person person(String givenName, String familyName, int age,
            Gender gender, State state, String email, boolean verified,
            String phone, boolean mobile) {
        return new Person(givenName, familyName, age, gender, state,
                new EmailAddress(email, verified),
                new PhoneNumber(phone, mobile),
                new PostalAddress(givenName + " " + familyName + ", " + state));
    }
}
