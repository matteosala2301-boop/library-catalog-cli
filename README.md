# Library Catalog CLI

Applicazione Java SE a riga di comando per gestire un catalogo bibliotecario organizzato ad albero (categorie, sotto-categorie e item).

**Repository:** `library-catalog-cli`  
**Package:** `edu.mt.epicode.s00027824`

## Panoramica

- Creazione di categorie e sotto-categorie.
- Aggiunta di item di tipi diversi (`PAPER`, `EBOOK`, `AUDIOBOOK`).
- Navigazione e ricerca nel catalogo.
- Salvataggio e caricamento da file CSV.
- Tutte le operazioni utente passano da **Exception Shielding**: input invalido → messaggio chiaro, niente crash né stack trace.

## Scelte di design

| Decisione | Scelta | Alternativa scartata | Perché |
|---|---|---|---|
| Interfaccia | CLI testuale | GUI (Swing/JavaFX) | Sufficiente per il dominio; focus su pattern e sicurezza, non su UI. |
| Struttura dati | **Composite** (albero) | Lista piatta | Il catalogo è gerarchico per natura (categorie annidate). |
| Creazione item | **Factory** | `new` sparsi in `Main` | Tre tipi con campi diversi; un solo punto di creazione da CLI e CSV. |
| Attraversamento | **Iterator** custom DFS | `for` su liste interne | Incapsula la visita senza esporre i figli del composite. |
| Protezione errori | **SafeCatalogService** (shield) | `try-catch` in `Main` | Separazione responsabilità; shield riusabile e testabile (Mockito). |
| Persistenza | CSV + Java I/O | Database | Soddisfa il requisito I/O senza dipendenze extra. |
| Ricerca | **Strategy** intercambiabile | `if/else` in `Main` | Criteri (titolo/autore/anno) estendibili senza modificare il service. |
| Output item | **Template Method** `describe()` | Formattazione duplicata | Layout comune con dettaglio specifico; validazione numerica centralizzata in `parsePositiveInt()`. |
| Stampa catalogo | `visitDepthFirst` + indentazione | Stampa piatta da iterator | Riflette la gerarchia reale (es. Hobbit sotto Fiction, non sotto SciFi). |
| Sanitizzazione | `sanitize()` (contenuti) + `sanitizePath()` (percorsi) su CLI **e CSV load** | Solo input CLI | Stesso trattamento per dati utente e righe file; i titoli con `..` restano validi, i path traversal no. |

## Pattern utilizzati

| Pattern | Classe | Perché |
|---|---|---|
| **Factory** | `LibraryItemFactory` | Centralizza la creazione dei tre tipi di item da CLI o CSV. |
| **Composite** | `CatalogComponent`, `Category`, `LibraryItem` | Il catalogo è un albero: categorie e item condividono la stessa interfaccia. |
| **Iterator** | `DepthFirstCatalogIterator` | Visita in profondità senza esporre la struttura interna del composite. |
| **Exception Shielding** | `SafeCatalogService` | Intercetta errori interni e li converte in `UserFacingException`. |

## Tecnologie utilizzate

| Tecnologia | Dove | Perché |
|---|---|---|
| **Collections** | `List` in `Category`, `Deque` nell'iteratore | Memorizza e attraversa i nodi del composite. |
| **Generics** | `List`, `Map`, `Stream`, metodo `<T> execute()` | Tipizzazione compile-time su contenitori, stream e shield. |
| **Java I/O** | `CsvCatalogRepository` | Persistenza su CSV con `BufferedReader` / `BufferedWriter`. |
| **Logging** | `java.util.logging` in service, repository, shield | Traccia operazioni ed errori interni senza esporli all'utente. |
| **JUnit 5** | `src/test/java/...` | 29 test: pattern, CSV (edge case), shielding, categorie duplicate, titoli con `..`. |

## Feature aggiuntive

| Feature | Classe / file | Perché |
|---|---|---|
| **Strategy** | `strategy/SearchStrategy` + implementazioni | Criteri di ricerca intercambiabili (TITLE, AUTHOR, YEAR) — menu `3`. |
| **Template Method** | `LibraryItem.describe()` | Layout comune via `formatSpecificDetail()`; `parsePositiveInt()` per pagine/durata; `validateSpecific()` per formato ebook. |
| **Stream API** | `CatalogService.search()`, `countItemsByType()` | Pipeline stream su iterator + `groupingBy` — menu `3` e `7`. |
| **Mockito** | `SafeCatalogServiceMockitoTest` | Mock del repository per testare lo shielding senza toccare il disco. |

## Setup ed esecuzione

Requisiti: Java 17+, Maven 3.9+

```bash
cd /path/to/library-catalog-cli
mvn test
mvn -q exec:java
```

Main class configurata in `pom.xml`: `edu.mt.epicode.s00027824.Main`.  
Alternativa: avviare `Main` dall'IDE.

**Demo rapida:** menu `6` → `sample/sample-catalog.csv`

## Test

La cartella `src/test/` contiene la suite **JUnit 5**. Non fa parte dell'app eseguibile, ma va inclusa nel repository:

```bash
mvn test
```

9 classi di test, 29 test totali.

## Diagrammi UML

### Diagramma delle classi

```mermaid
classDiagram
    direction TB

    class CatalogComponent {
        <<abstract>>
        +getName()
        +add()
        +getChildren()
        +isCategory()
    }

    class Category
    class LibraryItem {
        <<abstract>>
        +describe()
        #formatSpecificDetail()*
        #parsePositiveInt()
        #validateSpecific()
    }

    class PaperBook
    class Ebook
    class Audiobook

    class SearchStrategy {
        <<interface>>
        +matches()
    }

    class TitleSearchStrategy
    class AuthorSearchStrategy
    class YearSearchStrategy

    class LibraryItemFactory {
        +create()
    }

    class DepthFirstCatalogIterator {
        +hasNext()
        +next()
    }

    class CatalogService
    class SafeCatalogService
    class CatalogRepository {
        <<interface>>
    }
    class CsvCatalogRepository

    CatalogComponent <|-- Category
    CatalogComponent <|-- LibraryItem
    LibraryItem <|-- PaperBook
    LibraryItem <|-- Ebook
    LibraryItem <|-- Audiobook

    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. YearSearchStrategy
    CatalogRepository <|.. CsvCatalogRepository

    Category "1" *-- "0..*" CatalogComponent
    CatalogService --> Category
    CatalogService --> LibraryItemFactory
    CatalogService ..> DepthFirstCatalogIterator
    CatalogService ..> SearchStrategy
    SafeCatalogService --> CatalogService
    SafeCatalogService --> CsvCatalogRepository
```

### Diagramma architetturale

```mermaid
flowchart TB
    subgraph presentation ["Presentation"]
        Main["Main (CLI)"]
    end

    subgraph shield ["Exception Shielding"]
        Safe["SafeCatalogService"]
    end

    subgraph domain ["Domain"]
        CS["CatalogService"]
        Factory["LibraryItemFactory"]
        Iter["DepthFirstCatalogIterator"]
        Comp["Composite\nCategory / LibraryItem"]
        Strat["SearchStrategy"]
    end

    subgraph persistence ["Persistence"]
        Repo["CsvCatalogRepository"]
        CSV[("CSV")]
    end

    Main --> Safe
    Safe --> CS
    Safe --> Repo
    CS --> Strat
    CS --> Factory
    CS --> Iter
    CS --> Comp
    Repo --> CSV
```

## Struttura del progetto

```
src/main/java/edu/mt/epicode/s00027824/
├── Main.java
├── model/          Composite + Template Method
├── strategy/       Strategy (ricerca)
├── factory/        Factory
├── iterator/       Iterator
├── service/        CatalogService + SafeCatalogService
└── repository/     Persistenza CSV

src/test/java/...   Test JUnit 5 + Mockito
sample/               CSV di esempio per la demo
```

## Limitazioni note

- Interfaccia CLI minimale (nessuna GUI).
- **Categorie duplicate:** aggiungere due volte la stessa categoria sotto lo stesso genitore (menu `1`) produce un errore; il caricamento CSV riusa invece categorie già presenti tramite `ensureCategoryPath()`.
- **CSV a riga singola:** ogni record occupa una riga fisica; titoli/autori con newline sono bloccati da `sanitize()`. Le virgole e le virgolette nel titolo sono supportate (RFC 4180).
- Altri pattern opzionali non implementati (Observer, Builder, multithreading, ecc.).

## Sicurezza

- **Contenuti** (`sanitize()`): blocca valori vuoti e newline — su CLI e caricamento CSV (titolo, autore, tipo, valori specifici).
- **Percorsi** (`sanitizePath()`): blocca anche path traversal (`..`) e backslash — su path categoria, save/load CSV e `categoryPath` in load.
- Tutte le voci di menu (`1`–`7`) passano da `SafeCatalogService`, inclusa la stampa catalogo (menu `4`).
- Anno e campi numerici CSV validati (`parseNonNegativeInt`: rifiuta anni negativi).
- Pagine e durata audiolibro validate con un solo parse via `LibraryItem.parsePositiveInt()`.
- Eccezioni interne loggate lato server; l'utente vede solo messaggi `UserFacingException`.
