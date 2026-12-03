package it.uniud.tda.robomail;

import java.util.Objects;

/**
 * Missione: rappresentare in modo immutabile l'intenzione di contattare una
 * persona attraverso un canale, senza effettuare la consegna.
 *
 * @param recipient destinatario
 * @param channel canale richiesto
 */
public record ContactRequest(Person recipient, Channel channel) {
    /** @post Entrambe le componenti sono non null. */
    public ContactRequest {
        Objects.requireNonNull(recipient, "recipient");
        Objects.requireNonNull(channel, "channel");
    }

    /** @return una richiesta email per person; @post Nessun invio è eseguito. */
    public static ContactRequest emailTo(Person person) {
        return new ContactRequest(person, Channel.EMAIL);
    }

    /** @return una richiesta telefonica per person; @post Nessuna chiamata è eseguita. */
    public static ContactRequest phoneTo(Person person) {
        return new ContactRequest(person, Channel.PHONE);
    }

    /** @return una richiesta postale per person; @post Nessun invio è eseguito. */
    public static ContactRequest postalMailTo(Person person) {
        return new ContactRequest(person, Channel.POSTAL_MAIL);
    }
}
