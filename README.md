# PROG2004 Assessment 2 — Theme Park Attraction & Visitor Management System

Student: XinRui Yang (25259560)
Project name: `A2-xyang65` (rename the project and the submitted zip if your
MySCU username differs).

## How to compile and run

- Double-click `run.bat`, or from the project root run:

```
javac -encoding UTF-8 -d out src\*.java
java -cp out AssignmentTwo
```

The `AssignmentTwo` class holds the `main` method, split into eight numbered
sections matching Parts 1–8 of the assessment brief. Every change the system
makes prints a log message to the console.

## Source files

| File | Responsibility |
| --- | --- |
| `Person.java` | Abstract shared person: numeric ID, name, age, validation, getters, `toString()`. |
| `Staff.java` | Park staff; role; `performInspection(Inspectable)` coordinates the inspection lifecycle. |
| `Visitor.java` | Park visitor; ticket type; `Comparable` by age; `equals()`/`hashCode()` by ID. |
| `Inspectable.java` | Interface for anything that can be inspected: close/reopen, record outcome, report status. |
| `Attraction.java` | Abstract attraction: waiting line, history, operator, batch size, cycle count; shared cycle template method. |
| `Ride.java` | Ride; runs only with an operator, a non-empty line and no inspection closure; implements `Inspectable`. |
| `Show.java` | Show; runs whenever it has an operator, even to an empty house; not inspectable. |
| `Toilet.java` | Non-attraction facility that implements the same `Inspectable` contract. |
| `Park.java` | Registers attractions in a `HashMap`, tracks distinct visitors in a `HashSet`, keeps the park-wide total in an `AtomicInteger`. |
| `ParkFileHandler.java` | Text-file backup/restore: comma-separated records, try-with-resources, malformed-line and missing-file handling. |
| `AssignmentTwo.java` | Main demonstration for the eight parts. |

## Design decisions (for the video)

### Four pillars of OOP

- **Encapsulation**: all fields are `private`; external code reads them through
  getters. Constructor validation keeps every object in a valid state.
- **Inheritance**: `Staff` and `Visitor` extend `Person`; `Ride` and `Show`
  extend the abstract `Attraction`. Shared state and behaviour are written once
  in the parent class.
- **Polymorphism**: the shared `runCycle()` template calls the subtype's own
  `mayRun()` rule; a mixed collection of attractions is processed through the
  `Attraction` parent type.
- **Abstraction**: `Person` and `Attraction` are abstract (no generic
  person/attraction can be created); `Inspectable` declares an inspection
  contract without attraction-specific details.

### Collections used and why

| Collection | Where | Why this fit |
| --- | --- | --- |
| `LinkedList` (as `Queue`) | Waiting line | FIFO arrival order, no fixed cap; queue operations at both ends. |
| `ArrayList` | Visit history | Grows over the day; traversed, searched and sorted; repeats allowed. |
| `HashMap` | `Park` attractions | Direct single-step lookup by attraction ID. |
| `HashSet` | Distinct park visitors | Removes duplicates automatically; relies on `Visitor` equality by ID. |
| `AtomicInteger` | Park-wide served total | Safe concurrent updates from multiple attraction threads. |

### Concurrency

A fixed-thread-pool `ExecutorService` runs a ride and a show at the same time;
`shutdown()` plus `awaitTermination()` waits for every cycle to finish before
the final total is reported.

## Submission checklist

- [x] Java project source code (this folder)
- [ ] GitHub repository link (commit regularly with descriptive messages;
      invite the tutor and unit assessor as collaborators if private)
- [ ] WakaTime report/screenshots of time spent
- [ ] Short video (max 5 minutes) explaining the four OOP pillars and the
      collections chosen; upload to SCU OneDrive and add the shareable link
- [ ] GenAI declaration in the submission comments (see the comment block at
      the top of `AssignmentTwo.java`)
