# Course Prerequisite Grapher

[![CI](https://github.com/jordanen522/Course-Prerequisite-Grapher/actions/workflows/ci.yml/badge.svg)](https://github.com/jordanen522/Course-Prerequisite-Grapher/actions/workflows/ci.yml)

Built by [Jordan Eng](https://jordaneng.xyz)

Course Prerequisite Grapher reads a CSV file of course prerequisites and prints an order to take the courses in.
It rejects prerequisites that loop back on themselves, and it saves a [Mermaid](https://mermaid.js.org/) diagram
with each subject in its own color. The `data` folder holds the requirements for the UW Tacoma Bachelor of Science
in Computer Science and Systems.

## Example

`java -jar target/course-grapher.jar data/CoreCoursesBSCSS.csv` prints this plan:

```text
Core Courses BSCSS: 15 courses, no circular prerequisites.

Suggested order (courses that unlock the most come first):
   1. CSS Major  (unlocks 10)
   2. TCSS 305  (unlocks 5)
   3. TCSS 321  (unlocks 5)
   4. TCSS 342  (unlocks 4)
   5. TCSS 371  (unlocks 3)
   6. TMATH 125  (unlocks 3)
   7. TCSS 380  (unlocks 1)
   8. TCSS 372  (unlocks 1)
   9. TMATH 126  (unlocks 1)
  10. TCSS 325
  11. TCSS 343
  12. TCSS 360
  13. TCSS 422
  14. TMATH 208
  15. TMATH 390
```

It also saves this diagram as `data/CoreCoursesBSCSS.mmd`:

```mermaid
---
title: "Core Courses BSCSS"
---
flowchart TD
    CSS_Major["CSS Major"]
    TCSS_305["TCSS 305"]
    TCSS_321["TCSS 321"]
    TCSS_325["TCSS 325"]
    TCSS_371["TCSS 371"]
    TCSS_342["TCSS 342"]
    TCSS_343["TCSS 343"]
    TCSS_360["TCSS 360"]
    TCSS_380["TCSS 380"]
    TCSS_372["TCSS 372"]
    TCSS_422["TCSS 422"]
    TMATH_125["TMATH 125"]
    TMATH_126["TMATH 126"]
    TMATH_208["TMATH 208"]
    TMATH_390["TMATH 390"]

    CSS_Major --> TCSS_305
    CSS_Major --> TCSS_321
    CSS_Major --> TCSS_325
    CSS_Major --> TCSS_371
    TCSS_305 --> TCSS_342
    TCSS_321 --> TCSS_342
    TCSS_371 --> TCSS_372
    TCSS_371 --> TCSS_380
    TCSS_342 --> TCSS_343
    TCSS_342 --> TCSS_360
    TCSS_342 --> TCSS_380
    TCSS_380 --> TCSS_422
    TCSS_372 --> TCSS_422
    TMATH_125 --> TMATH_126
    TMATH_125 --> TMATH_208
    TMATH_126 --> TMATH_390

    classDef requirement fill:#fff,stroke:#333,stroke-width:2px,stroke-dasharray:5 5
    class CSS_Major requirement
    classDef subject_TCSS fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    class TCSS_305,TCSS_321,TCSS_325,TCSS_371,TCSS_342,TCSS_343,TCSS_360,TCSS_380,TCSS_372,TCSS_422 subject_TCSS
    classDef subject_TMATH fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
    class TMATH_125,TMATH_126,TMATH_208,TMATH_390 subject_TMATH
```

## Run it

You need Java 17 or newer and Maven. IntelliJ IDEA includes Maven.

1. Build the jar and run the tests:

	```bash
	mvn package
	```

2. Run the program on a CSV file:

	```bash
	java -jar target/course-grapher.jar data/CoreCoursesBSCSS.csv
	```

If you leave out the file name, the program asks for one. In IntelliJ IDEA, open the project folder and run
`coursegrapher.Main`.

The program saves the diagram next to the CSV file and replaces any earlier copy. The diagram takes the name of
the CSV file with `.csv` changed to `.mmd`. A file with any other name gets `.mmd` added, so the diagram never
overwrites the input. To see the diagram, paste it into the [Mermaid Live Editor](https://mermaid.live/) or into a
` ```mermaid ` block in a Markdown file on GitHub. IntelliJ IDEA and VS Code also preview `.mmd` files with a
Mermaid plugin.

If the prerequisites loop, the program prints the loop, writes no diagram, and exits with status 1:

```text
Error: Circular prerequisites: TCSS 142 -> TCSS 143 -> TCSS 305 -> TCSS 142
```

## CSV format

Line 1 is the diagram title. Every later line is one prerequisite pair, `prerequisite,course`. A pair means that
you finish `prerequisite` before you take `course`.

```text
Math Prerequisite Chain
TMATH 124,TMATH 125
TMATH 125,TMATH 126
TMATH 125,TMATH 208
```

The program reads the file with these rules:

- It trims spaces around each name and skips blank lines.
- It skips a row that has fewer than two names, and it ignores columns after the second.
- A duplicate row counts once.
- Course names cannot contain commas.
- The file must be UTF-8. In Excel, save it as **CSV UTF-8**.

## How the plan is ordered

The plan is a topological sort that uses Kahn's algorithm, so every course comes after all of its prerequisites.
When more than one course is ready, the course that unlocks the most later courses goes first. The count includes
courses it unlocks indirectly, and it counts each course once. Taking those courses first starts the long
prerequisite chains sooner. Ties keep the order of the file, and courses that unlock nothing come last.

Before it plans, the program checks for loops with a depth-first search. The search visits each course once and
follows each pair once, so its time grows linearly with the size of the file.

The plan does not know which quarters a course is offered in or how many credits fit in a quarter. Check it
against MyPlan before you register.

## Diagram rules

- A course code is a subject in capital letters followed by a three-digit number, such as `TCSS 342`. Each course
  code gets the color of its subject. There are six colors. After the sixth subject, the colors repeat.
- Any other name, such as `CSS Major` or `5 Credits Reasoning`, is a requirement. A requirement is white with a
  dashed border.
- Mermaid node IDs allow only letters, digits, and `_`, so the program changes every other character to `_`.
  `TCSS 101` becomes `TCSS_101`. When two names become the same ID, the second one gets a number, as in
  `TCSS_101_2`. A course named `end` gets the ID `n_end`, because Mermaid reserves `end`. Labels always show the
  original name.

## Sample data

| File | Contents |
| --- | --- |
| `data/AdmissionRequirementsBSCSS.csv` | Courses required for admission to the major |
| `data/CoreCoursesBSCSS.csv` | Core courses taken after admission |
| `data/SeniorElectivesBSCSS.csv` | Senior elective credit requirements |
| `data/GeneralEducationRequirementsBSCSS.csv` | General education credit requirements |
| `data/CompleteDegreeBSCSS.csv` | How the requirement groups combine into the full degree |

Every prerequisite pair between two TCSS or TMATH courses matches the UW Tacoma course catalog for
[TCSS](https://www.washington.edu/students/crscatt/tcss.html) and
[TMATH](https://www.washington.edu/students/crscatt/tmath.html), checked in December 2026. When the catalog
accepts any one of several courses, the data lists one of them.

## Tests

`mvn test` runs 37 JUnit tests. They cover CSV parsing, loop detection, the plan order, the Mermaid output, and
the command line. One test plans every file in `data` and checks that each course comes after its prerequisites.
GitHub Actions runs the tests on Java 17 and Java 25 for every pull request and every push to `main`. It then runs the program
on every file in `data`.

## Project layout

```text
Course-Prerequisite-Grapher/
├── data/                       Sample CSV files for the BS in Computer Science and Systems
├── src/main/java/coursegrapher/
│   ├── CourseGraph.java        CSV parsing, loop detection, and the course plan
│   ├── MermaidDiagram.java     Mermaid output
│   └── Main.java               Command line
├── src/test/java/coursegrapher/
│   ├── CourseGraphTest.java
│   ├── MermaidDiagramTest.java
│   └── MainTest.java
└── pom.xml                     Maven build
```

## License

This project uses the [MIT License](LICENSE).
