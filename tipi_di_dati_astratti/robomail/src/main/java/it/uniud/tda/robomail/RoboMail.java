package it.uniud.tda.robomail;

import java.io.PrintStream;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Missione: tradurre una richiesta di contatto in una richiesta al canale di
 * consegna appropriato, senza decidere quali persone contattare.
 */
public final class RoboMail {
    private final PrintStream output;

    /** @post Le richieste simulate sono scritte sullo standard output. */
    public RoboMail() {
        this(System.out);
    }

    /**
     * Crea un servizio che scrive le richieste sul flusso ricevuto.
     *
     * @param output destinazione della simulazione
     * @throws NullPointerException se output è null
     * @post Ogni richiesta accettata sarà descritta su output.
     */
    public RoboMail(PrintStream output) {
        this.output = Objects.requireNonNull(output, "output");
    }

    /**
     * @param person destinatario
     * @throws NullPointerException se person è null
     * @post È richiesta esattamente una consegna a person.email().
     */
    public void sendEmail(Person person) {
        Objects.requireNonNull(person, "person");
        output.println("Invio email a " + person.email());
    }

    /**
     * @param person destinatario
     * @throws NullPointerException se person è null
     * @post È richiesta esattamente una chiamata a person.phone().
     */
    public void call(Person person) {
        Objects.requireNonNull(person, "person");
        output.println("Chiamata a " + person.phone());
    }

    /**
     * @param person destinatario
     * @throws NullPointerException se person è null
     * @post È richiesta esattamente una consegna a person.postalAddress().
     */
    public void sendPostalMail(Person person) {
        Objects.requireNonNull(person, "person");
        output.println("Invio posta a " + person.postalAddress());
    }

    /**
     * Richiede un'email per le persone selezionate.
     *
     * @param directory rubrica da visitare
     * @param selector regola pura e stabile durante la chiamata
     * @throws NullPointerException se un argomento è null
     * @post Per ogni persona p, nell'ordine della rubrica, è richiesta una
     *       email se e solo se selector.test(p) è true; la rubrica è invariata.
     */
    public void emailMatching(PeopleDirectory directory,
            Predicate<Person> selector) {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(selector, "selector");
        for (Person person : directory) {
            if (selector.test(person)) {
                sendEmail(person);
            }
        }
    }
}
