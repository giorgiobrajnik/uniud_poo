package it.uniud.tda.robomail;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Missione: rappresentare una rubrica immutabile e offrire visite ordinate
 * dei profili che contiene.
 *
 * <p>Stato astratto: una sequenza finita di persone nell'ordine della
 * rubrica.</p>
 *
 * <p>Invariante di classe: la sequenza è finita e non contiene null.</p>
 */
public final class PeopleDirectory implements Iterable<Person> {
    /*
     * RI: people non è null, non contiene null e non è modificabile.
     * AF: people denota la sequenza astratta nello stesso ordine, compresi
     * eventuali duplicati.
     */
    private final List<Person> people;

    private PeopleDirectory(List<Person> people) {
        this.people = List.copyOf(people);
    }

    /**
     * Crea una rubrica acquisendo una copia non modificabile della sequenza.
     *
     * @param people persone nell'ordine desiderato
     * @return una rubrica indipendente dalla lista ricevuta
     * @throws NullPointerException se people o un suo elemento è null
     * @post Result contiene le stesse persone nello stesso ordine; modifiche
     *       successive alla lista non modificano result.
     */
    public static PeopleDirectory of(List<Person> people) {
        Objects.requireNonNull(people, "people");
        return new PeopleDirectory(people);
    }

    /**
     * Produce una visita indipendente e non modificabile.
     *
     * @return iteratore di tutte e sole le persone nell'ordine della rubrica
     * @post {@code remove()} non è supportata e la rubrica è invariata.
     */
    @Override
    public Iterator<Person> iterator() {
        return people.iterator();
    }

    /**
     * Produce una nuova sorgente sequenziale ordinata.
     *
     * @return nuovo stream delle persone nell'ordine della rubrica
     * @post Usare result non modifica la rubrica.
     */
    public Stream<Person> stream() {
        return people.stream();
    }
}
