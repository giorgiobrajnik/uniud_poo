package it.uniud.tda.robomail;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/** Mostra composizione, pigrizia, corto circuito e monouso degli stream. */
public final class Main02Stream {
    private Main02Stream() { }

    /** @param args non utilizzati; @post Stampa risultati e proprietà osservate. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();

        Stream<Person> people = directory.stream();
        Stream<Person> adults = people.filter(Person::isAdult);
        Optional<Person> firstAdult = adults.findFirst();
        System.out.println("Prima persona adulta: " + firstAdult.orElseThrow());

        Optional<Person> samePipeline = directory.stream()
                .filter(Person::isAdult)
                .findFirst();
        System.out.println("Pipeline concatenata: " + samePipeline.orElseThrow());

        AtomicInteger inspected = new AtomicInteger();
        Stream<Person> lazyPipeline = directory.stream()
                .filter(person -> {
                    inspected.incrementAndGet();
                    return person.isAdult();
                });
        System.out.println("Prima del terminale, persone esaminate: " + inspected.get());
        lazyPipeline.findFirst();
        System.out.println("Dopo findFirst, persone esaminate: " + inspected.get());

        System.out.println("forEachOrdered guida il consumo della pipeline:");
        directory.stream()
                .peek(person -> System.out.println(
                        "  richiesta dalla terminale: " + person.givenName()))
                .filter(Person::isAdult)
                .peek(person -> System.out.println(
                        "  supera filter: " + person.givenName()))
                .limit(2)
                .forEachOrdered(person -> System.out.println(
                        "  consumata: " + person.givenName()));

        Stream<Person> oneUse = directory.stream();
        System.out.println("Elementi: " + oneUse.count());
        try {
            oneUse.findFirst();
        } catch (IllegalStateException exception) {
            System.out.println("Lo stream non è riusabile: "
                    + exception.getClass().getSimpleName());
        }
    }
}
