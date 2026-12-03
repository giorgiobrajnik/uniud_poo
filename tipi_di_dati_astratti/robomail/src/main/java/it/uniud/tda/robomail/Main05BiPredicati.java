package it.uniud.tda.robomail;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;

/** Mostra BiPredicate, composizione, adattamento e cattura effectively final. */
public final class Main05BiPredicati {
    private Main05BiPredicati() { }

    /** @param args non utilizzati; @post Stampa l'esito dei predicati binari. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        Person anna = directory.iterator().next();

        BiPredicate<Person, State> hasState =
                (person, state) -> person.state() == state;
        BiPredicate<Person, Integer> isAtLeastAge =
                (person, minimumAge) -> person.age() >= minimumAge;
        BiPredicate<Person, State> isAdultIn = hasState.and(
                (person, state) -> person.isAdult());

        System.out.println("Anna vive in Texas: "
                + hasState.test(anna, State.TX));
        System.out.println("Anna ha almeno 18 anni: "
                + isAtLeastAge.test(anna, 18));
        System.out.println("Anna è adulta in Texas: "
                + isAdultIn.test(anna, State.TX));

        State targetState = State.TX;
        List<Person> adapted = directory.stream()
                .filter(person -> hasState.test(person, targetState))
                .toList();
        System.out.println("BiPredicate adattato a filter: " + adapted);

        Predicate<Person> namedAdaptation = livesIn(targetState);
        System.out.println("Predicato prodotto da livesIn: "
                + directory.stream().filter(namedAdaptation).toList());
    }
}
