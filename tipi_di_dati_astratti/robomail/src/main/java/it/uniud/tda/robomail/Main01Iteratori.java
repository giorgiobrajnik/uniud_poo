package it.uniud.tda.robomail;

import java.util.Iterator;

/** Mostra iteratore esplicito, for-each e visite indipendenti. */
public final class Main01Iteratori {
    private Main01Iteratori() { }

    /** @param args non utilizzati; @post Stampa le visite della rubrica. */
    public static void main(String[] args) {
        PeopleDirectory directory = ExampleData.directory();
        RoboMail roboMail = new RoboMail();

        System.out.println("Iteratore esplicito: email agli adulti");
        Iterator<Person> iterator = directory.iterator();
        while (iterator.hasNext()) {
            Person person = iterator.next();
            if (person.isAdult()) {
                roboMail.sendEmail(person);
            }
        }

        System.out.println("\nFor-each: chiamate agli adulti");
        for (Person person : directory) {
            if (person.isAdult()) {
                roboMail.call(person);
            }
        }

        Iterator<Person> firstVisit = directory.iterator();
        Iterator<Person> secondVisit = directory.iterator();
        System.out.println("\nVisite indipendenti: "
                + firstVisit.next() + " / " + secondVisit.next());

        try {
            firstVisit.remove();
        } catch (UnsupportedOperationException exception) {
            System.out.println("remove non supportata: "
                    + exception.getClass().getSimpleName());
        }
    }
}
