# RoboMail: iteratori e stream

Il sottoprogetto rende eseguibili gli esempi della dispensa
[`08-iteratori-stream.md`](../../docs/08-iteratori-stream.md). Il modello di
base è condiviso da tutti gli esempi:

- `Person` e i recapiti sono valori immutabili;
- `PeopleDirectory` possiede una copia non modificabile della sequenza ed
  espone soltanto `iterator()` e `stream()`;
- `RoboMail` conosce i meccanismi di consegna, non le regole delle campagne;
- `ContactRequest` separa la preparazione di un piano dalla sua esecuzione.

## Main disponibili

| Classe | Caso mostrato |
|---|---|
| `Main01Iteratori` | `Iterator`, `while`, for-each, visite indipendenti e `remove` non supportata |
| `Main02Stream` | pipeline, pigrizia, short-circuit, `peek`, `limit` e stream monouso |
| `Main03OperazioniTerminali` | `findFirst`, `findAny`, `toList`, `count`, match e `forEachOrdered` |
| `Main04Predicati` | classe anonima, lambda, method reference, `test`, `and`, `or`, `negate` |
| `Main05BiPredicati` | `BiPredicate`, soglie, composizione, adattamento e cattura effectively final |
| `Main06Filtri` | filtri singoli, consecutivi e composti |
| `Main07Map` | `Function`, trasformazione in email e preparazione/esecuzione di un piano |
| `Main08Reduce` | `reduce`, somma dei quadrati, `average` e `OptionalDouble` vuoto |
| `Main09EsempioNegativo` | pipeline eccessiva applicata alle sole classi base del caso RoboMail |

Il controesempio compila ed è eseguibile, ma resta intenzionalmente codice da
non imitare: mescola nella stessa pipeline regole, scelta del canale, effetti,
audit, gestione delle eccezioni e una riduzione mutabile.

Il frammento
[`VariabileCatturataRiassegnata.java.txt`](src/test/resources/non-compilabili/VariabileCatturataRiassegnata.java.txt)
conserva separatamente l'unico caso volutamente non compilabile della dispensa:
una lambda non può catturare una variabile locale che viene poi riassegnata.

## Esecuzione

Dalla directory `tipi_di_dati_astratti`:

```bash
mvn -pl robomail test
java -cp robomail/target/classes \
  it.uniud.tda.robomail.Main01Iteratori
```

Per eseguire un altro caso basta sostituire il nome della classe finale con
uno dei main elencati nella tabella.
