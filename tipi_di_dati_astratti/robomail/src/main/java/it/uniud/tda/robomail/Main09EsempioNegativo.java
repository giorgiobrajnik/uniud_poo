package it.uniud.tda.robomail;

import java.util.ArrayList;
import java.util.List;

/**
 * Controesempio compilabile: comprime selezione, scelta del canale, punteggio,
 * consegna, audit e aggregazione in una sola pipeline.
 *
 * <p>La classe usa intenzionalmente soltanto {@link Person},
 * {@link PeopleDirectory}, {@link ContactRequest} e {@link RoboMail}, così il
 * difetto di progetto è osservabile senza introdurre un secondo modello.</p>
 */
public final class Main09EsempioNegativo {
    private Main09EsempioNegativo() { }

    /**
     * Esegue l'esempio da non imitare.
     *
     * @param args non utilizzati
     * @post Stampa invii e audit e infine un report testuale mutabile.
     */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        RoboMail roboMail = new RoboMail();

        // Da non fare: esempio intenzionalmente eccessivo.
        List<String> report = directory.stream()
                .filter(person ->
                        (person.isAdult()
                                && (person.state() == State.TX
                                        || person.state() == State.KS)
                                && person.email().isVerified())
                        || (!person.isAdult()
                                && person.phone().isMobile()))
                .map(person -> {
                    Channel channel = person.email().isVerified()
                            ? Channel.EMAIL
                            : person.phone().isMobile()
                                    ? Channel.PHONE
                                    : Channel.POSTAL_MAIL;

                    int score = List.of(
                                    person.isAdult() ? 20 : 5,
                                    person.state() == State.TX ? 10 : 0,
                                    person.email().isVerified() ? 5 : 0)
                            .stream()
                            .reduce(0, Integer::sum);

                    ContactRequest request = switch (channel) {
                        case EMAIL -> ContactRequest.emailTo(person);
                        case PHONE -> ContactRequest.phoneTo(person);
                        case POSTAL_MAIL -> ContactRequest.postalMailTo(person);
                    };
                    return new ScoredRequest(request, score);
                })
                .filter(plan -> plan.score() >= 15)
                .map(plan -> {
                    try {
                        Person recipient = plan.request().recipient();
                        switch (plan.request().channel()) {
                            case EMAIL -> roboMail.sendEmail(recipient);
                            case PHONE -> roboMail.call(recipient);
                            case POSTAL_MAIL -> roboMail.sendPostalMail(recipient);
                        }
                        System.out.println("AUDIT successo: " + recipient);
                        return "SUCCESSO " + recipient;
                    } catch (DeliveryException exception) {
                        System.out.println("AUDIT fallimento: "
                                + exception.getMessage());
                        return "FALLIMENTO " + exception.getMessage();
                    }
                })
                .reduce(
                        new ArrayList<>(),
                        (partial, outcome) -> {
                            partial.add(outcome);
                            return partial;
                        },
                        (left, right) -> {
                            left.addAll(right);
                            return left;
                        });

        System.out.println("Report: " + report);
    }

    private record ScoredRequest(ContactRequest request, int score) { }
}
