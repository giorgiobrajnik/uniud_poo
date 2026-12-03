package it.uniud.tda.robomail;

import java.util.List;
import java.util.function.Function;

import static it.uniud.tda.robomail.PersonSelectors.livesIn;

/** Mostra trasformazioni in recapiti e in un piano di contatto immutabile. */
public final class Main07Map {
    private Main07Map() { }

    /** @param args non utilizzati; @post Prepara e poi esegue un piano email. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        RoboMail roboMail = new RoboMail();

        Function<Person, EmailAddress> emailOf = Person::email;
        List<EmailAddress> addresses = directory.stream()
                .filter(Person::isAdult)
                .map(emailOf)
                .toList();
        System.out.println("Email degli adulti: " + addresses);

        List<ContactRequest> plan = directory.stream()
                .filter(Person::isAdult)
                .filter(livesIn(State.TX))
                .map(ContactRequest::emailTo)
                .toList();
        System.out.println("Piano senza effetti: " + plan);

        System.out.println("Esecuzione separata del piano:");
        plan.stream()
                .forEachOrdered(request ->
                        roboMail.sendEmail(request.recipient()));
    }
}
