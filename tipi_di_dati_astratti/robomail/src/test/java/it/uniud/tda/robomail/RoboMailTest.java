package it.uniud.tda.robomail;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RoboMailTest {
    @Test
    void emailMatchingInviaSoloAgliAdultiInTexasENellOrdine() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        RoboMail roboMail = new RoboMail(
                new PrintStream(bytes, true, StandardCharsets.UTF_8));

        roboMail.emailMatching(ExampleData.directory(),
                ((java.util.function.Predicate<Person>) Person::isAdult)
                        .and(livesIn(State.TX)));

        String newline = System.lineSeparator();
        assertEquals("Invio email a anna@example.com" + newline
                        + "Invio email a maya@example.com" + newline,
                bytes.toString(StandardCharsets.UTF_8));
    }
}
