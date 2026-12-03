package it.uniud.tda.robomail;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/** Predicati riusabili sui profili di contatto. */
public final class PersonSelectors {
    private PersonSelectors() { }

    /**
     * Fissa lo Stato nel predicato binario di residenza.
     *
     * @param state Stato richiesto
     * @return predicato vero se e solo se la persona risiede in state
     * @throws NullPointerException se state è null
     * @post Invocare result non modifica la persona.
     */
    public static Predicate<Person> livesIn(State state) {
        Objects.requireNonNull(state, "state");
        BiPredicate<Person, State> hasState =
                (person, expected) -> person.state() == expected;
        return person -> hasState.test(person, state);
    }
}
