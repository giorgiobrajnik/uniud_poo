package it.uniud.tda.robomail;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PeopleDirectoryTest {
    @Test
    void copiaLaListaEProduceIteratoriIndipendentiNonModificabili() {
        Person anna = ExampleData.directory().iterator().next();
        List<Person> source = new ArrayList<>(List.of(anna));
        PeopleDirectory directory = PeopleDirectory.of(source);
        source.clear();

        Iterator<Person> first = directory.iterator();
        Iterator<Person> second = directory.iterator();
        assertNotSame(first, second);
        assertEquals(anna, first.next());
        assertEquals(anna, second.next());
        assertThrows(UnsupportedOperationException.class, first::remove);
        assertEquals(1, directory.stream().count());
    }

    @Test
    void ogniStreamENuovoEMonouso() {
        PeopleDirectory directory = ExampleData.directory();
        Stream<Person> first = directory.stream();
        Stream<Person> second = directory.stream();

        assertNotSame(first, second);
        assertEquals(5, first.count());
        assertThrows(IllegalStateException.class, first::findFirst);
        assertEquals(5, second.count());
    }

    @Test
    void rifiutaElementiNull() {
        List<Person> invalid = new ArrayList<>();
        invalid.add(null);
        assertThrows(NullPointerException.class,
                () -> PeopleDirectory.of(invalid));
    }
}
