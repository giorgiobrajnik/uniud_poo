# POO 2026 - Area di lavoro Java multiprogetto

Questa è un'area di lavoro Java multiprogetto organizzata con Maven per il corso di Programmazione 2026.

Per costruire questi esempi il docente ha fatto uso di strumenti di AI (codex di OpenAI e Copilot di GitHub).

## Per iniziare

### 1. Aprire l'area di lavoro in VS Code

```bash
code poo-2026.code-workspace
```

Oppure in VS Code: `File` → `Open Workspace from File` → selezionare `poo-2026.code-workspace`

### 2. Installare le estensioni richieste

All'apertura dell'area di lavoro, VS Code consiglierà di installare:
- **Extension Pack for Java** (Red Hat)
- **Maven for Java** (Microsoft)
- **Test Runner for Java** (Microsoft)
- **Debugger for Java** (Microsoft)

### 3. Compilare il progetto

```bash
mvn clean compile
```

### 4. Eseguire i test

```bash
mvn test
```

Oppure utilizzare l'esplora test di VS Code (nella barra laterale sinistra).

### 5. Eseguire l'applicazione

```bash
mvn exec:java -Dexec.mainClass="PizzaManagerDemo"
```

## Aggiungere nuovi progetti

Per aggiungere un nuovo progetto indipendente:

1. Creare una nuova cartella nella directory principale (ad esempio, `progetto-2`)
2. Creare la struttura Maven:
   ```bash
   mkdir -p progetto-2/src/{main/java,test/java}
   ```
3. Creare un file `pom.xml` (usare [pom.xml](esempio-pizzeria/pom.xml) come modello)
4. Aggiornare `poo-2026.code-workspace` per includere la nuova cartella:
   ```json
   {
     "folders": [
       { "path": "esempio-pizzeria", "name": "Esempio Pizzeria" },
       { "path": "progetto-2", "name": "Progetto 2" }
     ]
   }
   ```

## Comandi Maven

| Comando | Scopo |
|---------|---------|
| `mvn clean` | Rimuovere i file generati dalla compilazione |
| `mvn compile` | Compilare il codice sorgente |
| `mvn test` | Eseguire i test unitari |
| `mvn package` | Creare il file JAR |
| `mvn install` | Installare nel repository locale |
| `mvn clean install` | Eseguire il ciclo completo di compilazione |

## Versione di Java

Questo progetto utilizza Java 11. Assicurarsi di avere installato JDK 11 o una versione successiva:

```bash
java -version
javac -version
```

## Test

I test si trovano in `src/test/java/` e utilizzano JUnit 5.

Eseguire un test specifico:
```bash
mvn test -Dtest=MenuItemTest
```

Eseguire tutti i test:
```bash
mvn test
```

## Risoluzione dei problemi

### Estensione Java non trovata
Assicurarsi di installare l'Extension Pack for Java. Andare in Estensioni (Ctrl+Shift+X) e cercare "Extension Pack for Java".

### Maven non trovato
Installare Maven:
```bash
# Linux/macOS
brew install maven  # oppure apt-get install maven

# Windows
choco install maven
```

Verificare l'installazione: `mvn -version`

### Classi non trovate durante la compilazione
Eseguire `mvn clean compile` per ricompilare l'intero progetto.

### I test non vengono eseguiti
1. Assicurarsi che i file di test si trovino in `src/test/java/`
2. I nomi delle classi di test devono terminare con `Test`
3. I metodi di test devono essere annotati con `@Test` (JUnit 5)

## Link utili

- [Documentazione di Maven](https://maven.apache.org/)
- [Guida utente di JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [Estensione Java per VS Code](https://code.visualstudio.com/docs/languages/java)
