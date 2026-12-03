package it.uniud.tda.robomail;

import org.junit.jupiter.api.Test;

import java.util.List;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamOperationsTest {
    @Test
    void filterEMapMantengonoOrdine() {
        List<String> emails = ExampleData.directory().stream()
                .filter(Person::isAdult)
                .filter(livesIn(State.TX))
                .map(Person::email)
                .map(EmailAddress::value)
                .toList();

        assertEquals(List.of("anna@example.com", "maya@example.com"),
                emails);
    }

    @Test
    void reduceSommaLeEtaDegliAdulti() {
        int total = ExampleData.directory().stream()
                .filter(Person::isAdult)
                .map(Person::age)
                .reduce(0, Integer::sum);

        assertEquals(96, total);
    }

    @Test
    void mapCostruisceUnPianoSenzaEseguirlo() {
        List<ContactRequest> plan = ExampleData.directory().stream()
                .filter(Person::isAdult)
                .filter(livesIn(State.TX))
                .map(ContactRequest::emailTo)
                .toList();

        assertEquals(2, plan.size());
        assertEquals(Channel.EMAIL, plan.getFirst().channel());
        assertEquals("Anna", plan.getFirst().recipient().givenName());
    }
}
