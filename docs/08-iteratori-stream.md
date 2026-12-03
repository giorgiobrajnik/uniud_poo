# Iterare sui contenuti di un TDA: iteratori e stream


> Dispensa per il corso di Programmazione Orientata agli Oggetti e Laboratorio
> Giorgio Brajnik - Dicembre 2026


> Questa dispensa prosegue il lavoro sui tipi di dati astratti sviluppato in
> [*Tipi di dati astratti, stato e rappresentazione*](07-TDA.md). Gli esempi
> mostrano soltanto le parti necessarie a discutere i contratti di iterazione:
> costruttori, controlli ordinari e dettagli non pertinenti sono omessi. Salvo
> indicazione contraria, i parametri non sono `null`.

---

# Per approfondire

## Documentazione Java

- La documentazione di [`Iterable<T>`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/lang/Iterable.html)
  specifica il protocollo che consente a un oggetto di essere sorgente del
  ciclo `for-each`.
- La documentazione di [`Iterator<E>`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/Iterator.html)
  descrive `hasNext`, `next`, l'operazione opzionale `remove` e le relative
  eccezioni.
- La documentazione del pacchetto
  [`java.util.stream`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/stream/package-summary.html)
  presenta sorgenti, operazioni intermedie, operazioni terminali, valutazione
  pigra e riduzioni; l'interfaccia
  [`Stream<T>`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/stream/Stream.html)
  contiene i contratti delle singole operazioni.
- Il pacchetto
  [`java.util.function`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/function/package-summary.html)
  raccoglie le interfacce funzionali standard, tra cui `Predicate`, `Function`,
  `Consumer` e `BinaryOperator`.
- La sezione [15.27 della Java Language
  Specification](https://docs.oracle.com/javase/specs/jls/se27/html/jls-15.html#jls-15.27)
  definisce sintassi, tipo ed esecuzione delle espressioni lambda.
- La documentazione di
  [`ConcurrentModificationException`](https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/ConcurrentModificationException.html)
  chiarisce il significato e i limiti del comportamento *fail-fast*.

## Libri di riferimento

- B. Liskov, J. Guttag, *Program Development in Java: Abstraction,
  Specification, and Object-Oriented Design*, Addison-Wesley, 2001 (cap. 6).
  Collega iteratori, specifiche e indipendenza dalla rappresentazione.
- J. Bloch, *Effective Java*, 3rd ed., Addison-Wesley, 2018 (cap. 7). Discute
  lambda, stream, assenza di effetti collaterali e scelta tra cicli e pipeline.

---

# 1. Il problema: astrarre sui contenuti elencabili

Un contenitore visto come TDA non è soltanto una struttura dati: possiede uno
stato astratto, un protocollo e invarianti propri. I client hanno però bisogno
di elaborarne i contenuti in modi che il progettista non può prevedere tutti in
anticipo.

Nel caso di una rubrica, un client potrebbe voler:

- selezionare le persone maggiorenni;
- trovare la prima persona residente in un certo Stato;
- ottenere gli indirizzi email di alcuni destinatari;
- calcolare statistiche sulle persone selezionate;
- richiedere l'invio di messaggi attraverso canali differenti.

Queste operazioni non appartengono tutte alla missione del contenitore. Il
client deve poter costruire le elaborazioni che gli servono senza accedere alla
rappresentazione interna e senza costringere la classe a offrire un metodo per
ogni possibile filtro, trasformazione o aggregazione.

La scelta pone tre problemi distinti:

1. **esposizione della rappresentazione**: restituire la struttura interna può
   consentire al client di violare l'invariante del TDA;
2. **costo della copia**: una copia difensiva completa protegge il contenitore,
   ma materializza tutti gli elementi anche quando il client ne usa pochi;
3. **crescita incontrollata del protocollo**: aggiungere una funzione per ogni
   elaborazione produce un'API grande, incoerente e comunque incompleta.

## 1.1 Non restituire la lista interna

Supponiamo che `PeopleDirectory` rappresenti una rubrica mediante una lista:

```java
private final List<Person> people;
```

Il metodo seguente espone direttamente la rappresentazione:

```java
// Da non fare.
public List<Person> people() {
    return people;
}
```

Se la lista è modificabile, il client può aggiungere, rimuovere o sostituire
persone senza passare attraverso il protocollo del TDA:

```java
directory.people().clear();
```

La modifica può violare l'invariante e rende lo stato della rubrica dipendente
da alias esterni. Rinominare il metodo `getPeople()` non cambia il problema: un
getter può esporre la rappresentazione tanto quanto un campo pubblico.

## 1.2 La copia completa non è sempre necessaria

Una copia difensiva impedisce al client di modificare la lista interna:

```java
public List<Person> people() {
    return new ArrayList<>(people);
}
```

Questa soluzione costruisce però tutta la copia prima che il client possa usare
il primo elemento. Il costo è $O(n)$ in tempo e spazio anche se il client cerca
soltanto la prima persona che soddisfa una condizione.

Restituire `List.copyOf(people)` rende il risultato non modificabile, ma offre
comunque l'intero protocollo di `List` e materializza una nuova lista quando la
copia non può essere evitata. Se il client deve soltanto visitare gli elementi,
è preferibile esporre un protocollo più piccolo.

## 1.3 Un protocollo per la visita

`Iterator<E>` separa la posizione della visita dal contenitore. Il client può
chiedere se esiste un elemento successivo e ottenerlo senza ricevere la lista:

```java
Iterator<Person> people = directory.iterator();
while (people.hasNext()) {
    Person person = people.next();
    use(person);
}
```

Se il contenitore implementa `Iterable<Person>`, lo stesso protocollo alimenta
il ciclo `for-each`:

```java
for (Person person : directory) {
    use(person);
}
```

Uno `Stream<Person>` offre invece un protocollo di iterazione interna, adatto a
comporre selezioni, trasformazioni e aggregazioni. Né l'iteratore né lo stream
richiedono che il client riceva la lista interna.

Il contratto della visita deve comunque precisare:

- quali elementi vengono prodotti e in quale ordine;
- se gli elementi possono comparire più volte;
- che cosa accade se il client tenta una rimozione;
- se ogni chiamata crea una visita indipendente;
- se usare la visita può modificare il contenitore.

Nel seguito `PeopleDirectory` possiede una lista privata e immutabile. Non
costruisce un proprio algoritmo di visita: restituisce direttamente
l'iteratore e lo stream forniti dalla lista. La sicurezza deriva dal fatto che
la lista non è modificabile e non viene mai esposta come `List<Person>`.

---

# 2. Caso di studio: RoboMail

L'obiettivo di questo esempio è preparare e inviare comunicazioni a sottoinsiemi diversi di una
rubrica. Alcuni esempi:

- inviare email a tutte le persone maggiorenni;
- inviare posta alle persone residenti in Texas;
- telefonare alle persone maggiorenni residenti in un certo Stato;
- ottenere l'elenco degli indirizzi email dei destinatari.

## 2.1 I TDA coinvolti

`Person` è un valore immutabile. Qui interessano soltanto questi osservatori:

```java
/**
 * TDA Person
 *
 * Missione: rappresentare il profilo di contatto immutabile di una persona,
 * usato per selezionare destinatari e scegliere un recapito.
 *
 * Stato astratto: nome, cognome, età, genere e recapiti di una persona.
 *
 * Invariante di classe:
 *  - 0 <= age <= 150;
 *  - nome e cognome non sono vuoti;
 *  - genere, stato di residenza e recapiti non sono null;
 *  - email, telefono e indirizzo postale sono valori validi dei rispettivi
 *    TDA.
 */
public final class Person {
    public String givenName()
    public String familyName()
    public int age()
    public Gender gender()
    public State state()
    public EmailAddress email()
    public PhoneNumber phone()
    public PostalAddress postalAddress()

    /** POST: result == (age() >= 18); questa persona è invariata. */
    public boolean isAdult()
}
```

Ogni osservatore restituisce la corrispondente componente dello stato astratto
e lascia invariata la persona. `EmailAddress`, `PhoneNumber` e
`PostalAddress` sono a loro volta valori immutabili: non sono stringhe o
oggetti mutabili appartenenti alla rappresentazione di `Person`.


`PeopleDirectory` è un contenitore immutabile:

```java
/**
 * TDA PeopleDirectory
 *
 * Missione: rappresentare una rubrica immutabile e offrire visite ordinate
 * dei profili che contiene.
 *
 * Stato astratto: una sequenza finita di Person nell'ordine della rubrica.
 *
 * Invariante di classe: la sequenza è finita e non contiene null.
 */
public final class PeopleDirectory implements Iterable<Person> {
    private final List<Person> people;

    private PeopleDirectory(List<Person> people) {
        this.people = List.copyOf(people);
    }

    /**
     * PRE: people non contiene null.
     * POST:
     *  - result contiene le stesse persone, nello stesso ordine di people;
     *  - modificare successivamente people non modifica result;
     *  - people è invariata.
     */
    public static PeopleDirectory of(List<Person> people) {
        Objects.requireNonNull(people);
        return new PeopleDirectory(people);
    }

    /**
     * POST:
     *  - result visita tutte e sole le persone nell'ordine della rubrica;
     *  - non consente remove e non modifica la rubrica;
     *  - ogni invocazione produce un iteratore indipendente.
     */
    @Override
    public Iterator<Person> iterator() {
        return people.iterator();
    }

    /**
     * POST: result è un nuovo stream sequenziale e ordinato delle persone;
     *       usare result non modifica la rubrica.
     */
    public Stream<Person> stream() {
        return people.stream();
    }
}
```

`List.copyOf` costruisce la rappresentazione posseduta e non modificabile
della rubrica. `PeopleDirectory` non implementa un cursore, non crea classi
anonime e non costruisce uno spliterator: `iterator()` restituisce
`people.iterator()` e `stream()` restituisce `people.stream()`.

La rappresentazione soddisfa il seguente RI:

```text
- people non è null e non contiene null;
- people non è modificabile;
- nessun riferimento a una lista modificabile condivisa contribuisce allo
  stato della rubrica.
```

La funzione di astrazione associa `people` alla sequenza delle stesse persone,
nello stesso ordine. Eventuali duplicati rimangono parte della sequenza.

La delega è sicura perché la lista non è modificabile e gli elementi `Person`
sono immutabili. L'iteratore della lista non consente `remove()`; ogni chiamata
crea un iteratore nuovo. Analogamente, ogni chiamata a `people.stream()` crea
uno stream nuovo sulla stessa sequenza ordinata. La lista rimane privata: il
client riceve i protocolli di visita, non la rappresentazione.

`RoboMail` non rappresenta una collezione né un valore matematico: è un
**servizio applicativo**. La sua missione è tradurre una richiesta di contatto
in una richiesta al canale di consegna appropriato. Non decide chi
selezionare:

```java
/**
 * Missione: tradurre una richiesta di contatto in una richiesta al canale di
 * consegna appropriato, senza decidere quali persone contattare.
 *
 * Cosa sa: come richiedere una consegna tramite email, telefono e posta
 * ordinaria.
 * Cosa sa fare: richiedere la consegna al recapito appropriato della persona
 * ricevuta.
 */
public final class RoboMail {
    /**
     * PRE: person.email() è un recapito valido.
     * POST: è stata richiesta esattamente una consegna a person.email().
     * ECCEZIONI: DeliveryException se il servizio non accetta la richiesta.
     */
    public void sendEmail(Person person) {
        System.out.println("Invio email a " + person.email());
    }

    /**
     * PRE: person.phone() è un recapito valido.
     * POST: è stata richiesta esattamente una chiamata a person.phone().
     * ECCEZIONI: DeliveryException se il servizio non accetta la richiesta.
     */
    public void call(Person person)

    /**
     * PRE: person.postalAddress() è un recapito valido.
     * POST: è stata richiesta esattamente una consegna a
     *       person.postalAddress().
     * ECCEZIONI: DeliveryException se il servizio non accetta la richiesta.
     */
    public void sendPostalMail(Person person)
}
```

Il `println` simula la richiesta di consegna; in un sistema reale il metodo
delegherebbe a un servizio di invio. In questo esempio `DeliveryException` è
un'eccezione unchecked.

La rubrica conosce le persone, il client conosce la regola della campagna e
`RoboMail` conosce il meccanismo di consegna. Nessuna classe assume tutte e tre
le responsabilità.

## 2.2 Prima soluzione: iteratore e condizione fissa

Con un iteratore esplicito il client può selezionare i maggiorenni:

```java
Iterator<Person> iterator = directory.iterator();
while (iterator.hasNext()) {
    Person person = iterator.next();
    if (person.isAdult()) {
        roboMail.sendEmail(person);
    }
}
```

Il ciclo `for-each` esprime la stessa iterazione in forma più compatta:

```java
for (Person person : directory) {
    if (person.isAdult()) {
        roboMail.sendEmail(person);
    }
}
```

Questa soluzione è appropriata per un singolo caso. Diventa ripetitiva se la
stessa struttura «visita, verifica, invia» compare per molti criteri e canali.
Non sarebbe una buona risposta aggiungere a `RoboMail` metodi come
`emailAdults`, `emailAdultsInTexas`, `callWomenInKansas` e così via.

## 2.3 Dall'iterazione esterna agli stream

Nel ciclo precedente è il client a governare la visita: chiede una persona
alla volta, verifica la condizione e decide quando proseguire. Si parla di
**iterazione esterna**.

Uno `Stream<T>` consente invece di descrivere una sequenza di elaborazioni; è
la libreria a richiedere gli elementi alla sorgente e a invocare le funzioni
fornite dal client. Si parla di **iterazione interna**. Uno stream non è un
contenitore e non possiede necessariamente gli elementi:.

Una pipeline è formata da:

1. una **sorgente**, qui `directory.stream()`;
2. zero o più **operazioni intermedie**, come `filter` e `map`;
3. una **operazione terminale**, come `findFirst`, `toList`, `forEachOrdered`
   o `reduce`.

`PeopleDirectory` offre la sorgente implementando `stream()` per delega alla
lista interna:

```java
public Stream<Person> stream() {
    return people.stream();
}
```

Il client ottiene lo stream invocando il metodo sulla rubrica:

```java
Stream<Person> people = directory.stream();
```

Si aggiunge quindi l'operazione intermedia che seleziona le persone
maggiorenni:

```java
Stream<Person> adults = people.filter(Person::isAdult);
```

Infine, l'operazione terminale cerca la prima persona selezionata:

```java
Optional<Person> firstAdult = adults.findFirst();
```

La stessa pipeline si scrive normalmente concatenando le operazioni:

```java
Optional<Person> firstAdult = directory.stream()
        .filter(Person::isAdult)
        .findFirst();
```

`filter` è un'operazione intermedia: costruisce una nuova fase della pipeline,
ma non visita subito la rubrica. `findFirst` è terminale: avvia il consumo e si
arresta appena trova un elemento che supera il filtro. Questa valutazione
**pigra** evita di esaminare il suffisso della rubrica quando il risultato è
già noto.

Anche `limit`, `anyMatch`, `allMatch`, `noneMatch` e `findAny` possono
arrestarsi prima di consumare l'intera sorgente. Al contrario, `toList` e
`forEachOrdered` devono normalmente visitare tutti gli elementi prodotti dalle
fasi precedenti.

Un'operazione è detta **terminale** perché conclude la pipeline: non restituisce
un altro stream sul quale aggiungere operazioni, ma produce un risultato finale
— per esempio un valore, una collezione o un effetto — e avvia la visita degli
elementi richiesta per ottenerlo.

Uno stream è **monouso**. Dopo un'operazione terminale non può essere
riutilizzato:

```java
Stream<Person> people = directory.stream();
long count = people.count();
Optional<Person> first = people.findFirst(); // IllegalStateException
```

È `PeopleDirectory` a essere riutilizzabile. Ogni chiamata a `stream()` crea
una pipeline nuova, così come ogni chiamata a `iterator()` crea una visita
indipendente.

Le funzioni passate alla pipeline devono essere **non interferenti**: non
devono modificare la rubrica mentre viene visitata. Nel nostro esempio
`PeopleDirectory` e `Person` sono immutabili, quindi selezione e trasformazione
non possono alterare la sorgente.

L'operazione terminale `forEachOrdered` riceve un `Consumer<T>`, cioè
un'interfaccia funzionale che rappresenta un'operazione applicata a un valore e
che non restituisce un risultato:

```java
@FunctionalInterface
public interface Consumer<T> {
    void accept(T value);
}
```

`sendEmail` non deve chiamarsi `accept`. Il riferimento al metodo crea un
`Consumer<Person>` il cui `accept(person)` delega a
`roboMail.sendEmail(person)`:

```java
Consumer<Person> emailSender = roboMail::sendEmail;
```

Per qualsiasi oggetto `person`, invocare `emailSender.accept(person)` equivale
quindi a invocare `roboMail.sendEmail(person)`.

Per esempio, la pipeline seguente invia un'email a tutte le persone maggiorenni
nello stesso ordine in cui compaiono nella rubrica:

```java
Consumer<Person> emailSender = roboMail::sendEmail;

directory.stream()
        .filter(Person::isAdult)
        .forEachOrdered(emailSender);
```

`forEachOrdered` invoca `accept` per ogni persona prodotta dalla pipeline;
tramite `emailSender`, ogni invocazione esegue `sendEmail`, rispettando l'ordine
della rubrica. Gli effetti sono quindi collocati nell'operazione terminale, non
nascosti dentro `filter` o `map`.

## 2.4 Rendere il criterio un valore: `Predicate<Person>`

`filter` conserva gli elementi per i quali una condizione è vera. Il suo
parametro è un `Predicate<? super T>`; nella forma essenziale:

```java
@FunctionalInterface
public interface Predicate<T> {
    boolean test(T value);
}
```

Per una persona, il predicato `Person::isAdult` ha il contratto seguente:

```text
POST: result è true se e solo se person.isAdult() è true;
      person è invariata.
```

`filter` conserva una persona se e solo se il predicato restituisce `true` e
mantiene l'ordine relativo delle persone selezionate.

Un predicato è un comportamento che può essere assegnato a una variabile e
passato come parametro. Questa possibilità è utile anche senza stream:

```java
/**
 * PRE:
 *  - selector non modifica directory né le persone visitate;
 *  - selector dà la stessa risposta per la stessa persona durante la chiamata.
 * POST:
 *  - per ogni persona p nella directory, viene richiesta una email
 *    a p se e solo se selector.test(p) è true;
 *  - le richieste seguono l'ordine della directory;
 *  - directory e persone sono invariate.
 * ECCEZIONI:
 *  - propaga l'eventuale DeliveryException; le richieste precedenti restano
 *    effettuate, nessuna successiva viene tentata e directory è invariata.
 */
public void emailMatching(
        PeopleDirectory directory,
        Predicate<Person> selector) {
    for (Person person : directory) {
        if (selector.test(person)) {
            sendEmail(person);
        }
    }
}
```

Il client può fornire regole differenti senza modificare `RoboMail`:

```java
Predicate<Person> isAdult = Person::isAdult;
Predicate<Person> isTeenager =
        person -> person.age() >= 13 && person.age() <= 19;
Predicate<Person> livesInTexas =
        person -> person.state() == State.TX;
Predicate<Person> adultInTexas = isAdult.and(livesInTexas);
Predicate<Person> adultOutsideTexas =
        isAdult.and(livesInTexas.negate());

roboMail.emailMatching(directory, isAdult);
roboMail.emailMatching(directory, isTeenager);
roboMail.emailMatching(directory, adultInTexas);
roboMail.emailMatching(directory, adultOutsideTexas);
```

Ogni variabile rappresenta una funzione da `Person` a `boolean`. Il predicato
può essere valutato direttamente mediante `test`:

```java
boolean selected = adultInTexas.test(person);
```

`and`, `or` e `negate` costruiscono nuovi predicati senza modificare quelli di
partenza. Per esempio, una campagna rivolta a maggiorenni oppure adolescenti
può usare:

```java
Predicate<Person> adultOrTeenager = isAdult.or(isTeenager);
```

Lo stesso predicato può essere espresso con una classe anonima, una lambda o
un riferimento a metodo:

```java
Predicate<Person> isAdultAnonymous = new Predicate<>() {
    @Override
    public boolean test(Person person) {
        return person.isAdult();
    }
};

Predicate<Person> isAdultLambda = person -> person.isAdult();
Predicate<Person> isAdultReference = Person::isAdult;
```

Le tre forme hanno lo stesso contratto. Lambda e riferimento a metodo
eliminano il cerimoniale della classe anonima quando il comportamento è breve.
Non rendono superfluo assegnare un nome significativo a una regola di dominio.

## 2.5 `BiPredicate` e predicati parametrizzati

Un `BiPredicate<T, U>` rappresenta una condizione con due argomenti
potenzialmente di tipo diverso. La sua forma essenziale è:

```java
@FunctionalInterface
public interface BiPredicate<T, U> {
    boolean test(T first, U second);
}
```

Per esempio, la residenza dipende da una persona e da uno Stato:

Supponendo che `anna` e `luca` siano due valori `Person`:

```java
BiPredicate<Person, State> livesIn =
        (person, state) -> person.state() == state;

boolean annaLivesInTexas = livesIn.test(anna, State.TX);
boolean lucaLivesInKansas = livesIn.test(luca, State.KS);
```

Un altro `BiPredicate` può confrontare l'età con una soglia:

```java
BiPredicate<Person, Integer> isAtLeastAge =
        (person, minimumAge) -> person.age() >= minimumAge;

boolean annaCanVote = isAtLeastAge.test(anna, 18);
boolean lucaIsAtLeastThirty = isAtLeastAge.test(luca, 30);
```

Anche `BiPredicate` offre `and`, `or` e `negate`, purché i predicati composti
abbiano gli stessi due tipi di argomento:

```java
BiPredicate<Person, State> isAdultIn = livesIn.and(
        (person, state) -> person.isAdult());

boolean selected = isAdultIn.test(anna, State.TX);
```

`Stream.filter` richiede però un `Predicate<Person>`, cioè una condizione con
un solo argomento. Fissando lo Stato si può adattare `livesIn` alla forma
richiesta:

```java
State targetState = State.TX;

List<Person> residents = directory.stream()
        .filter(person -> livesIn.test(person, targetState))
        .toList();
```

Quando la stessa trasformazione serve più volte, è utile darle un nome con un
metodo che produce il `Predicate<Person>` specifico:

```java
/**
 * POST: per ogni persona p, result.test(p) è true se e solo se
 *       p.state() == state; invocare result non modifica p.
 */
public static Predicate<Person> livesIn(State state) {
    Objects.requireNonNull(state);
    BiPredicate<Person, State> hasState =
            (person, expected) -> person.state() == expected;
    return person -> hasState.test(person, state);
}
```

La regola specifica si ottiene componendo due predicati:

```java
Predicate<Person> isAdult = Person::isAdult;
Predicate<Person> adultInTexas = isAdult.and(livesIn(State.TX));
```

Il contratto risultante è «vero se e solo se la persona è maggiorenne e
risiede in Texas».

Una lambda può usare una variabile locale esterna soltanto se è `final` o
**effettivamente final**, cioè non riassegnata dopo l'inizializzazione:

```java
State targetState = State.TX;
Predicate<Person> livesInTarget =
        person -> person.state() == targetState;
```

Il seguente codice non compila:

```java
State targetState = State.TX;
Predicate<Person> livesInTarget =
        person -> person.state() == targetState;
targetState = State.CA; // non è più effettivamente final
```

La limitazione non impedisce di modificare un oggetto mutabile catturato;
farlo dentro una pipeline introdurrebbe stato condiviso e renderebbe più
difficile ragionare sul risultato.

## 2.6 La stessa selezione con una pipeline

Con gli stream non serve che `RoboMail` implementi il ciclo per ogni forma di
predicato:

```java
directory.stream()
        .filter(Person::isAdult)
        .filter(livesIn(State.TX))
        .forEachOrdered(roboMail::sendEmail);
```

`filter` separa la selezione; `forEachOrdered` è l'operazione terminale che
esegue l'effetto rispettando l'ordine di incontro. Le richieste vengono quindi
presentate nell'ordine della rubrica, salvo che il contratto del servizio
interrompa l'elaborazione con un'eccezione.

Non si deve conservare e riusare la pipeline per tre canali:

```java
// Da non fare: selected viene consumato dalla prima operazione terminale.
Stream<Person> selected = directory.stream().filter(Person::isAdult);
selected.forEachOrdered(roboMail::sendEmail);
selected.forEachOrdered(roboMail::call);
```

Occorrono stream nuovi:

```java
directory.stream()
        .filter(Person::isAdult)
        .forEachOrdered(roboMail::sendEmail);

directory.stream()
        .filter(Person::isAdult)
        .forEachOrdered(roboMail::call);
```

Se è essenziale che esattamente lo stesso insieme, calcolato nello stesso
istante, venga usato più volte, lo si può materializzare consapevolmente in
una lista e documentarne il costo.

## 2.7 `map`: preparare dati e richieste

Mentre `filter` decide quali elementi conservare, `map` trasforma ogni
elemento in un altro valore. Il tipo rilevante è `Function<T, R>`:

```java
@FunctionalInterface
public interface Function<T, R> {
    R apply(T value);
}
```

`T` è il tipo in ingresso e `R` quello in uscita. Nel riferimento
`Person::email`, `T` è `Person` e `R` è `EmailAddress`.

Per ottenere gli indirizzi email dei maggiorenni:

```java
List<EmailAddress> addresses = directory.stream()
        .filter(Person::isAdult)
        .map(Person::email)
        .toList();
```

Il contratto complessivo è:

```text
POST:
 - result contiene l'indirizzo email di ogni persona maggiorenne;
 - gli indirizzi seguono l'ordine della rubrica;
 - persone e rubrica sono invariate.
```

Il tipo della pipeline cambia da `Stream<Person>` a
`Stream<EmailAddress>`. `map` non modifica la persona: produce un nuovo flusso
di risultati. Usarlo per eseguire un effetto e restituire artificiosamente lo
stesso elemento nasconderebbe l'intento; gli effetti semplici appartengono a
un'operazione terminale come `forEachOrdered`.

Per separare ancora meglio calcolo ed effetti si può produrre un piano di
contatto immutabile:

```java
/**
 * TDA ContactRequest
 *
 * Missione: rappresentare in modo immutabile l'intenzione di contattare
 * una persona attraverso un canale, senza effettuare la consegna.
 *
 * Stato astratto: destinatario e canale della richiesta futura.
 * Invariante di classe: recipient e channel non sono null e il destinatario
 * possiede un recapito valido per quel canale.
 */
public record ContactRequest(
        Person recipient,
        Channel channel) {

    public ContactRequest {
        Objects.requireNonNull(recipient);
        Objects.requireNonNull(channel);
    }

    /**
     * POST:
     *  - result.recipient().equals(person);
     *  - result.channel() == Channel.EMAIL;
     *  - person è invariata e non viene effettuata alcuna consegna.
     */
    public static ContactRequest emailTo(Person person) {
        return new ContactRequest(person, Channel.EMAIL);
    }
}
```

La preparazione è priva di effetti esterni:

```java
List<ContactRequest> plan = directory.stream()
        .filter(Person::isAdult)
        .filter(livesIn(State.TX))
        .map(ContactRequest::emailTo)
        .toList();
```

In un secondo momento un componente di consegna può eseguire il piano. Questo
confine rende possibile verificare l'intera selezione senza inviare messaggi.

Poiché questo piano contiene richieste create con `emailTo`, la fase di
consegna può eseguirlo in ordine delegando ogni invio a `RoboMail`:

```java
plan.stream()
        .forEachOrdered(request ->
                roboMail.sendEmail(request.recipient()));
```

La lambda estrae il destinatario da ciascuna richiesta; `forEachOrdered` esegue
l'effetto mantenendo l'ordine del piano. La preparazione del piano rimane così
separata dalla sua esecuzione.

## 2.8 `reduce`: statistiche sui destinatari

Una riduzione combina una sequenza di valori in un solo risultato. La forma
usata qui riceve un valore identità e un operatore binario. Per la somma delle
età, zero è l'identità e `Integer::sum` è associativo:

$$
(a+b)+c = a+(b+c).
$$

La somma delle età dei destinatari adulti è:

```java
int totalAge = directory.stream()
        .filter(Person::isAdult)
        .map(Person::age)
        .reduce(0, Integer::sum);
```

In una riduzione, l'**accumulatore** è l'operazione che combina il risultato
parziale con l'elemento successivo e produce il nuovo risultato parziale. In
questo esempio `Integer::sum` combina la somma calcolata fino a quel momento con
l'età successiva, partendo dal valore identità `0`.

Separare la trasformazione dalla riduzione evita errori. Per esempio, la
somma dei quadrati delle età si esprime prima trasformando ciascuna età e poi
sommando:

```java
int sumOfSquaredAges = directory.stream()
        .map(Person::age)
        .map(age -> age * age)
        .reduce(0, Integer::sum);
```

L'accumulatore non deve modificare un unico oggetto condiviso. Per costruire
una lista si usa `toList()` o un `Collector`; `reduce` è adatto quando esistono
una vera identità e un'operazione associativa.

Per la media esiste una riduzione specializzata che gestisce anche l'insieme
vuoto:

```java
OptionalDouble averageAge = directory.stream()
        .filter(Person::isAdult)
        .mapToInt(Person::age)
        .average();
```

Chiamare senza controllo `averageAge.getAsDouble()` violerebbe il protocollo
di `OptionalDouble` quando non vi sono adulti. Il client deve decidere che cosa
significhi quel caso, per esempio mostrare «nessun destinatario» oppure usare
`orElse(0.0)` se zero è davvero il valore richiesto dalla specifica.

Il client può gestire esplicitamente entrambi i casi:

```java
if (averageAge.isPresent()) {
    System.out.println("Età media: " + averageAge.getAsDouble());
} else {
    System.out.println("Nessun destinatario");
}
```

Se invece la specifica stabilisce che l'assenza di destinatari debba essere
rappresentata dal valore `0.0`, si può fornire quel valore predefinito:

```java
double displayedAverage = averageAge.orElse(0.0);
System.out.println("Età media: " + displayedAverage);
```


## 2.9 Dove devono stare le regole

Non tutte le condizioni devono essere lambda scritte dal client. La regola
«maggiorenne significa età almeno 18» appartiene al modello di `Person` oppure
a una policy di dominio esplicita, non va duplicata come `p.age() >= 18` in
decine di pipeline. La regola «questa campagna contatta adulti residenti in
Texas» appartiene invece alla configurazione della campagna e può essere
composta dal client.

La flessibilità non richiede di rendere pubblici i campi. I predicati usano
osservatori astratti come `isAdult()` e `state()`. In questo modo una persona
può cambiare rappresentazione senza rompere le selezioni.

---

# 3. Un esempio da non imitare: quando le lambda oscurano la logica

La sintassi compatta può indurre a comprimere in una sola pipeline selezione,
regole tariffarie, scelta del canale, invio, gestione degli errori, audit e
statistiche. Il risultato seguente è intenzionalmente problematico:

```java
// Da non fare: esempio intenzionalmente eccessivo.
CampaignReport report = directory.stream()
        .filter(person ->
                (person.isAdult()
                        && campaign.allowedStates().contains(person.state())
                        && !suppressionList.contains(person.email()))
                || (campaign.includeMinorsWithConsent()
                        && consentRegistry.hasConsent(person)))
        .map(person -> {
            Channel channel = person.email().isVerified()
                    ? Channel.EMAIL
                    : person.phone().isMobile()
                            ? Channel.SMS
                            : Channel.POSTAL_MAIL;

            BigDecimal score = campaign.rules().stream()
                    .filter(rule -> rule.appliesTo(person))
                    .map(rule -> rule.scoreFor(person))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return new ContactPlan(person, channel, score,
                    templateEngine.render(
                            campaign.templateFor(channel), person));
        })
        .filter(plan -> plan.score().compareTo(campaign.minimumScore()) >= 0)
        .map(plan -> {
            try {
                DeliveryReceipt receipt = switch (plan.channel()) {
                    case EMAIL -> gateway.sendEmail(plan);
                    case SMS -> gateway.sendSms(plan);
                    case POSTAL_MAIL -> gateway.sendPostalMail(plan);
                };
                audit.recordSuccess(plan, receipt);
                return DeliveryOutcome.success(plan, receipt);
            } catch (DeliveryException exception) {
                audit.recordFailure(plan, exception);
                return DeliveryOutcome.failure(plan, exception);
            }
        })
        .reduce(
                CampaignReport.empty(),
                (partial, outcome) -> {
                    partial.add(outcome);
                    return partial;
                },
                (left, right) -> {
                    left.merge(right);
                    return left;
                });
```

Il problema non è che la pipeline sia «funzionale». In realtà mescola stili e
responsabilità senza disciplina:

- il primo `filter` contiene due politiche e precedenze logiche difficili da
  verificare a colpo d'occhio;
- il primo `map` sceglie il canale, valuta regole e renderizza un template;
- il secondo `map` non è una trasformazione pura: invia messaggi e scrive
  nell'audit;
- il controllo delle eccezioni è nascosto dentro una lambda;
- la riduzione muta `CampaignReport.empty()`, rendendo fragile il ragionamento
  e pericoloso un futuro passaggio a `parallel()`;
- un breakpoint su «la pipeline» non rivela direttamente quale fase abbia
  prodotto un piano errato;
- le singole regole non hanno nomi né contratti isolati;
- un test della selezione rischia di attivare anche template, gateway e audit.

`peek` è un'operazione intermedia che lascia passare invariati gli elementi e,
durante il consumo, esegue il `Consumer` ricevuto sugli elementi effettivamente
attraversati. Per esempio, `peek(System.out::println)` stampa gli elementi che
raggiungono quel punto della pipeline. Essendo pigro, senza un'operazione
terminale non esegue nulla; inoltre, un'operazione a corto circuito o
un'ottimizzazione può evitare la visita di alcuni elementi.

Inserire numerosi `peek(System.out::println)` non aiuta a capire il design.
`peek` è utile per osservazioni diagnostiche locali, ma non sostituisce fasi con
responsabilità esplicite.

