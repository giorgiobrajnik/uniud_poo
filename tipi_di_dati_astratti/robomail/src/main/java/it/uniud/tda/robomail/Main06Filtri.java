package it.uniud.tda.robomail;

import java.util.List;
import java.util.function.Predicate;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;

/** Mostra filtri singoli, consecutivi, composti e limitati. */
public final class Main06Filtri {
    private Main06Filtri() { }

    /** @param args non utilizzati; @post Stampa i sottoinsiemi selezionati. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();

        List<Person> adults = directory.stream()
                .filter(Person::isAdult)
                .toList();
        System.out.println("Adulti: " + adults);

        List<Person> adultsInTexas = directory.stream()
                .filter(Person::isAdult)
                .filter(livesIn(State.TX))
                .toList();
        System.out.println("Adulti in Texas, due filtri: " + adultsInTexas);

        Predicate<Person> adultInTexas =
                ((Predicate<Person>) Person::isAdult).and(livesIn(State.TX));
        List<Person> sameSelection = directory.stream()
                .filter(adultInTexas)
                .toList();
        System.out.println("Adulti in Texas, filtro composto: " + sameSelection);

        List<Person> firstTwoAdults = directory.stream()
                .filter(Person::isAdult)
                .limit(2)
                .toList();
        System.out.println("Primi due adulti: " + firstTwoAdults);
    }
}
