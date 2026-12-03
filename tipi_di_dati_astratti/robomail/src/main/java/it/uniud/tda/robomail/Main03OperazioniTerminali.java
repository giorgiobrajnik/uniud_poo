package it.uniud.tda.robomail;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Mostra le operazioni terminali citate nella dispensa. */
public final class Main03OperazioniTerminali {
    private Main03OperazioniTerminali() { }

    /** @param args non utilizzati; @post Stampa risultati ed esegue invii ordinati. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        RoboMail roboMail = new RoboMail();

        Optional<Person> firstAdult = directory.stream()
                .filter(Person::isAdult)
                .findFirst();
        Optional<Person> anyTexan = directory.stream()
                .filter(person -> person.state() == State.TX)
                .findAny();
        List<Person> adults = directory.stream()
                .filter(Person::isAdult)
                .toList();
        long adultCount = directory.stream()
                .filter(Person::isAdult)
                .count();
        boolean anyMinor = directory.stream()
                .anyMatch(person -> !person.isAdult());
        boolean allHaveEmail = directory.stream()
                .allMatch(person -> person.email() != null);
        boolean noneOlderThanOneHundred = directory.stream()
                .noneMatch(person -> person.age() > 100);

        System.out.println("findFirst: " + firstAdult.orElseThrow());
        System.out.println("findAny: " + anyTexan.orElseThrow());
        System.out.println("toList: " + adults);
        System.out.println("count: " + adultCount);
        System.out.println("anyMatch, esiste un minore: " + anyMinor);
        System.out.println("allMatch, tutti hanno email: " + allHaveEmail);
        System.out.println("noneMatch, nessuno supera 100 anni: "
                + noneOlderThanOneHundred);

        System.out.println("forEachOrdered:");
        Consumer<Person> emailSender = roboMail::sendEmail;
        directory.stream()
                .filter(Person::isAdult)
                .forEachOrdered(emailSender);
    }
}
