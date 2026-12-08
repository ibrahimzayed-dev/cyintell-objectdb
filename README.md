# Cyintell ODB - IS421 Object Oriented Database project

An object-oriented database application for **Cyintell**, an IT infrastructure and
cybersecurity contractor in Egypt. Built with **Java 17**, **JPA (javax.persistence 2.2)**
and **ObjectDB 2.9**, with a **Swing** desktop application on top.

The database is a single ObjectDB file (`db/cyintell.odb`). There is no relational
schema, no SQL and no foreign keys: clients, projects, invoices and payments are
stored as Java objects, and the relations between them are plain object references.

---

## Participants

> **TO BE FILLED IN BEFORE SUBMISSION** - replace the placeholder lines below with the
> real names and group numbers, for example `- Mohammed Safwat Ali Saleh (G2)`.

- _[Participant 1 - full name] (G_)_
- _[Participant 2 - full name] (G_)_

---

## What the application does

Cyintell sells infrastructure and security projects to companies: structured cabling,
networking, CCTV, servers, cybersecurity and VoIP. The application keeps track of:

- the **clients** Cyintell works for,
- the **engineers** who deliver the work,
- the **systems and services** on the price list,
- the **projects** that combine a client, a set of engineers and a set of systems,
- the **invoices** raised against each project,
- the **payments** received against each invoice.

Every screen of the GUI reads and writes the same ObjectDB file through an
`EntityManager`, and every write runs inside an explicit transaction
(`begin` / `commit` / `rollback`).

---

## Entity model

Six entity types, five relations:

| Entity        | Main fields                                                                 | Relations                                                                 |
|---------------|-----------------------------------------------------------------------------|---------------------------------------------------------------------------|
| `Client`      | name, industry, contactPerson, email, phone, city, clientSince               | `@OneToMany` -> `Project` (mapped by `project.client`)                     |
| `Engineer`    | fullName, role, specialization, certification, monthlySalary, hireDate      | `@ManyToMany` -> `Project` (inverse side)                                  |
| `ServiceItem` | name, category (enum), unitPrice, vendor, description                       | `@ManyToMany` -> `Project` (inverse side)                                  |
| `Project`     | code, title, budget, status (enum), startDate, endDate                      | `@ManyToOne` -> `Client`, `@ManyToMany` -> `Engineer`, `@ManyToMany` -> `ServiceItem`, `@OneToMany` -> `Invoice` |
| `Invoice`     | invoiceNumber, amount, issueDate, dueDate, status (enum)                    | `@ManyToOne` -> `Project`, `@OneToMany` -> `Payment`                       |
| `Payment`     | amount, paidOn, method (enum), reference                                    | `@ManyToOne` -> `Invoice`                                                  |

Enumerations: `ProjectStatus`, `ServiceCategory`, `InvoiceStatus`, `PaymentMethod`.

The many-to-many relations use two join tables, `PROJECT_ENGINEER` and
`PROJECT_SERVICE`. Invoices and payments are saved through `CascadeType.ALL`:
persisting a client saves its projects, their invoices and their payments.

Source: `src/main/java/eg/cyintell/is421/entity/`.

---

## CRUD operations

All of it goes through an `EntityManager` obtained from the `EntityManagerFactory`
of the persistence unit `cyintell-pu` (see `db/Db.java`).

| Operation | How it is done |
|-----------|----------------|
| **Create** | `em.persist(entity)` inside `tx.begin()` ... `tx.commit()` - see `Seed.seed()` and every `save*` method in `service/CyintellService.java` |
| **Read**   | `em.find(Entity.class, id)` and JPQL queries - see `Demo.read()` |
| **Update** | changing a *managed* entity inside the transaction, and `em.merge(detachedEntity)` for a detached one - see `Demo.update()` |
| **Delete** | `em.remove(entity)`, including deleting a project together with its invoices through the cascade - see `Demo.delete()` |

`Db.write(...)` wraps a unit of work in a transaction and rolls back if anything
throws; `Db.read(...)` runs a read-only unit of work.

---

## Queries

The brief asks for the generic `Query`, the type-safe `TypedQuery`, named queries,
named and ordinal parameters, and aggregate queries. All of them are used.

| # | Kind | Where |
|---|------|-------|
| 1 | Plain `Query`, untyped `List`, named parameter | `Demo.queries()` section 5, GUI query 1 |
| 2 | `TypedQuery<Project>` with `:named` parameter | section 6, GUI query 2 |
| 3 | `TypedQuery<Engineer>` with ordinal `?1` parameter | section 7, GUI query 3 |
| 4 | `@NamedQuery` (`Project.findByStatus`) with parameter | section 8, GUI query 4 |
| 5 | `@NamedQuery` with `LIKE` (`Project.findByClientName`) | section 8 |
| 6 | `@NamedQuery` with `LEFT JOIN ... IS NULL` (`Engineer.findWithoutProjects`) | section 8, GUI query 12 |
| 7 | `@NamedQuery` (`Invoice.findUnpaid`) | section 8, GUI query 5 |
| 8 | Aggregate `COUNT / SUM / AVG / MIN / MAX` on projects | section 9, GUI query 6 |
| 9 | Aggregate on services and on payments | section 9 |
| 10 | Aggregate on invoices (`Invoice.amountSummary`) | section 9, GUI query 7 |
| 11 | `GROUP BY` on project status (`Project.budgetByStatus`) | section 10, GUI query 8 |
| 12 | `JOIN` + `GROUP BY` on clients (`Invoice.totalPerClient`) | section 10, GUI query 9 |
| 13 | `GROUP BY` on engineers (`Project.engineerWorkload`) | section 10, GUI query 10 |
| 14 | `GROUP BY` on payments (`Payment.totalPerMethod`) | section 10, GUI query 11 |

Named queries are declared on the entities with `@NamedQuery` / `@NamedQueries`, for
example:

```java
@NamedQuery(name = "Project.budgetSummary",
            query = "SELECT COUNT(p), SUM(p.budget), AVG(p.budget), MIN(p.budget), "
                  + "MAX(p.budget) FROM Project p")
```

---

## The GUI (bonus)

A Swing desktop application, started by `run-gui.sh` (class `eg.cyintell.is421.Main`).

| Tab | What it does |
|-----|--------------|
| **Dashboard** | live totals computed by the aggregate queries; can load the sample data into an empty database |
| **Clients** | table + form: new / save / delete a client |
| **Engineers** | table + form: new / save / delete an engineer |
| **Services** | the price list: new / save / delete a service item |
| **Projects** | table + form with a client drop-down and multi-select lists for engineers and installed systems |
| **Invoices** | invoice table + form, plus the payments of the selected invoice (add / delete a payment) |
| **Queries** | runs each of the 13 JPQL queries above and prints the rows |

Screenshots (taken from the running application):

![Dashboard](docs/screenshots/01-dashboard.png)
![Projects](docs/screenshots/03-projects.png)
![Invoices](docs/screenshots/04-invoices.png)
![Queries](docs/screenshots/05-queries.png)

The GUI was tested by driving it: a client was created through the form
(`docs/screenshots/06-client-created-through-the-form.png`), read back from the
`.odb` file, then deleted through the form
(`docs/screenshots/07-client-deleted-through-the-form.png`).

---

## Requirements

- **JDK 17 or newer** (`javac` and `java` on the `PATH`, or `JAVA_HOME` set).
- The two jars are already in `lib/`:
  - `objectdb.jar` - ObjectDB 2.9.6 (from https://m2.objectdb.com/com/objectdb/objectdb/2.9.6/)
  - `javax.persistence-api-2.2.jar` - the JPA API that ObjectDB implements

No Maven, Gradle or Eclipse is required to build and run, but a `pom.xml` is included
if you prefer to open the project in an IDE.

## How to run

```bash
./build.sh      # compiles everything into out/classes
./run-demo.sh   # wipes db/cyintell.odb, seeds it and runs every CRUD step and query
./run-gui.sh    # opens the Swing application on the existing database
```

`run-demo.sh` writes the whole transcript of the run; a saved copy of a real run is in
`docs/demo-output.txt`.

To run it in **Eclipse**: *File > New > Java Project*, uncheck "use default location"
and point at this folder, then *Properties > Java Build Path > Libraries > Add External
JARs* and add both jars from `lib/`. Run `eg.cyintell.is421.Main` for the GUI or
`eg.cyintell.is421.Demo` for the console walkthrough. The ObjectDB distribution also
ships `explorer.exe` / `explorer.jar`, which opens `db/cyintell.odb` in table and tree
form.

## The database file

`db/cyintell.odb` is committed with the sample data, as the brief asks for the `.odb`
to be in the repository. Delete it (or run `run-demo.sh`, which deletes it first) to
start from an empty database; the Dashboard tab can then load the sample data again.

## Project layout

```
cyintell-odb/
  build.sh                 compile everything into out/classes
  run-demo.sh              console demo: CRUD + every query, on a fresh database
  run-gui.sh               start the Swing application
  pom.xml                  optional Maven/IDE descriptor
  lib/                     objectdb.jar, javax.persistence-api-2.2.jar
  db/cyintell.odb          the ObjectDB database (sample data)
  docs/demo-output.txt     transcript of a real run
  docs/screenshots/        GUI screenshots
  src/main/resources/META-INF/persistence.xml   the persistence unit
  src/main/java/eg/cyintell/is421/
      Main.java            GUI entry point
      Demo.java            console walkthrough (CRUD + queries)
      Seed.java            sample data
      db/Db.java           EntityManagerFactory, read/write helpers
      entity/              the six entities and four enums
      service/             database operations used by the GUI
      ui/                  Swing screens
```

## Notes and known limitations

- **No bulk JPQL `UPDATE` / `DELETE`.** ObjectDB 2.9 does not implement them (it answers
  `Unexpected query token 'UPDATE'`), so the batch section of the demo selects the rows
  and changes or removes them inside one transaction instead. Same result, different
  mechanism.
- **`IS EMPTY` and `SIZE(...)`** on the many-to-many collections are rejected by this
  ObjectDB build, so "engineers with no project" is written as
  `SELECT e FROM Engineer e LEFT JOIN e.projects p WHERE p IS NULL`.
- Dates are stored as `java.util.Date` with `@Temporal(DATE)`, so they are written as
  `yyyy-mm-dd` in the forms.
- The console demo deletes a project and a payment on purpose, to show delete and the
  cascade; that is why the numbers in `docs/demo-output.txt` change between sections.
