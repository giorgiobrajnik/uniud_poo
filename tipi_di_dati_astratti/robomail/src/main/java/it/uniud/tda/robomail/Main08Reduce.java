package it.uniud.tda.robomail;

import java.util.OptionalDouble;

/** Mostra reduce con identità e una riduzione specializzata per la media. */
public final class Main08Reduce {
    private Main08Reduce() { }

    /** @param args non utilizzati; @post Stampa somme e medie calcolate. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();

        int totalAdultAge = directory.stream()
                .filter(Person::isAdult)
                .map(Person::age)
                .reduce(0, Integer::sum);
        int sumOfSquaredAges = directory.stream()
                .map(Person::age)
                .map(age -> age * age)
                .reduce(0, Integer::sum);
        OptionalDouble averageAdultAge = directory.stream()
                .filter(Person::isAdult)
                .mapToInt(Person::age)
                .average();

        System.out.println("Somma età degli adulti: " + totalAdultAge);
        System.out.println("Somma dei quadrati delle età: "
                + sumOfSquaredAges);
        if (averageAdultAge.isPresent()) {
            System.out.println("Età media degli adulti: "
                    + averageAdultAge.getAsDouble());
        } else {
            System.out.println("Nessun destinatario");
        }

        PeopleDirectory withoutAdults = PeopleDirectory.of(directory.stream()
                .filter(person -> !person.isAdult())
                .toList());
        double displayedAverage = withoutAdults.stream()
                .filter(Person::isAdult)
                .mapToInt(Person::age)
                .average()
                .orElse(0.0);
        System.out.println("Media senza destinatari, default esplicito: "
                + displayedAverage);
    }
}
