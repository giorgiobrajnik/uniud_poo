package it.uniud.tda.robomail;

import java.util.function.Predicate;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;

/** Mostra classe anonima, lambda, method reference e composizione di predicati. */
public final class Main04Predicati {
    private Main04Predicati() { }

    /** @param args non utilizzati; @post Valuta e usa le regole dimostrative. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        Person anna = directory.iterator().next();

        Predicate<Person> isAdultAnonymous = new Predicate<>() {
            @Override
            public boolean test(Person person) {
                return person.isAdult();
            }
        };
        Predicate<Person> isAdultLambda = person -> person.isAdult();
        Predicate<Person> isAdultReference = Person::isAdult;

        System.out.println("Classe anonima: " + isAdultAnonymous.test(anna));
        System.out.println("Lambda: " + isAdultLambda.test(anna));
        System.out.println("Riferimento a metodo: " + isAdultReference.test(anna));

        Predicate<Person> isTeenager =
                person -> person.age() >= 13 && person.age() <= 19;
        Predicate<Person> livesInTexas = livesIn(State.TX);
        Predicate<Person> adultInTexas = isAdultReference.and(livesInTexas);
        Predicate<Person> adultOutsideTexas =
                isAdultReference.and(livesInTexas.negate());
        Predicate<Person> adultOrTeenager = isAdultReference.or(isTeenager);

        printMatches("Adulti in Texas (and)", directory, adultInTexas);
        printMatches("Adulti fuori dal Texas (negate)", directory,
                adultOutsideTexas);
        printMatches("Adulti o adolescenti (or)", directory, adultOrTeenager);

        System.out.println("\nPredicate passato a RoboMail:");
        new RoboMail().emailMatching(directory, adultInTexas);
    }

    private static void printMatches(String label, PeopleDirectory directory,
            Predicate<Person> selector) {
        System.out.println(label + ": " + directory.stream()
                .filter(selector)
                .toList());
    }
}
