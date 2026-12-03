package it.uniud.tda.robomail;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonTest {
    @Test
    void profiloImmutabileConUguaglianzaPerValore() {
        Person first = person(18);
        Person same = person(18);

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
        assertTrue(first.isAdult());
        assertFalse(person(17).isAdult());
    }

    @Test
    void rifiutaEtaENomiNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> person(-1));
        assertThrows(IllegalArgumentException.class, () -> person(151));
        assertThrows(IllegalArgumentException.class, () -> new Person(
                " ", "Rossi", 18, Gender.FEMALE, State.TX,
                new EmailAddress("anna@example.com", true),
                new PhoneNumber("123", true),
                new PostalAddress("Austin")));
    }

    private static Person person(int age) {
        return new Person("Anna", "Rossi", age, Gender.FEMALE, State.TX,
                new EmailAddress("anna@example.com", true),
                new PhoneNumber("123", true),
                new PostalAddress("Austin"));
    }
}
