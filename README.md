# PROG2004 Assessment 2

A Java console simulation of one day at a theme park. The entry point is `src/AssignmentTwo.java`. Each of its eight labelled sections uses independent demonstration state.

## Compile and run

Use a JDK. This project was verified with JDK 21 and has no external dependencies. In your IDE, open this folder, use `src` as the source folder and run `AssignmentTwo.main`.

Run these commands from PowerShell in the project folder.

```powershell
$sourceFiles = (Get-ChildItem -Path src -Filter '*.java').FullName
javac -encoding UTF-8 -Xlint:all -Werror -d out $sourceFiles
java -cp out AssignmentTwo
```

On macOS or Linux, run the following commands from the project folder.

```sh
javac -encoding UTF-8 -Xlint:all -Werror -d out src/*.java
java -cp out AssignmentTwo
```

## What to observe

| Part | Console evidence |
| --- | --- |
| 1 | Staff and visitor details, then visitors in ascending age order |
| 2 | Operator assignment and removal, ride dispatch and toilet use refused during inspection, and outcomes recorded on reopening |
| 3 | A waiting line before and after the first arrival is called |
| 4 | ID-based membership, repeat visits, and history in service order, age order, and name then ticket order |
| 5 | Batches limited by capacity, refusal without an operator, refusal during inspection, refusal for an empty ride, and a completed show cycle with an empty audience |
| 6 | ID lookup and duplicate registration handling, with five admissions from three distinct visitors |
| 7 | A field-by-field restart check, resumed operation, missing and unreadable backup handling, and three invalid records skipped while valid records survive |
| 8 | Three worker jobs finish before the program reports seven admissions. Log order depends on thread scheduling |

## Design decisions

- **People and identity.** `Person` centralises validation and holds private immutable fields. `Staff` and `Visitor` add role and ticket type. Visitor IDs are strings of digits so leading zeros survive. `equals` and `hashCode` use visitor ID. `compareTo` orders a list by age, and a separate comparator orders by name then ticket type.
- **Operating rules.** `Attraction.runCycle` checks the operator, applies the subtype rule, transfers a bounded batch and increments the cycle count. `Ride` and `Show` supply the differing rules. `Inspectable` lets staff start and finish the same lifecycle on a ride or toilet. Closing for inspection prevents use and finishing records the outcome.
- **Collections.** A `Queue<Visitor>` backed by a `LinkedList` supports FIFO admissions. An `ArrayList` history keeps service order and repeat visits. Sorting a copy preserves that order. The park uses a `LinkedHashMap` for direct lookup with stable reporting order and a `HashSet` for distinct visitors.
- **Backup.** A UTF-8 file starts with `PARK|1`. Attraction rows give the type, capacity, cycle count and ride inspection state. Operator, waiting and visit rows use the attraction ID. Pipe and line breaks are reserved separators, so model text fields reject them. Try-with-resources closes files. An unreadable file returns no park, and a malformed data record is skipped with its line number. Save after the workers finish for a park-wide snapshot.
- **Concurrency.** Each attraction has one job in a bounded `ExecutorService`. `invokeAll` waits for the jobs and `Future.get` surfaces worker failures. Each attraction synchronises its own state. A park-owned `SeatCounter` synchronises admissions across all attractions, including restored and repeat visits.

## Development assistance

OpenAI Codex generated and verified this reference implementation from the assessment brief and assisted with Git and packaging. The unit's assessment instructions determine whether and how generated code can be used. See the [SCU GenAI guidance](https://www.scu.edu.au/current-students/learning-zone/academic-integrity-turnitin-and-genai/).
