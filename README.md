# Course Prerequisite Grapher

[![CI](https://github.com/jordanen522/Course-Prerequisite-Grapher/actions/workflows/ci.yml/badge.svg)](https://github.com/jordanen522/Course-Prerequisite-Grapher/actions/workflows/ci.yml)

Built by [Jordan Eng](https://jordaneng.xyz)

Course Prerequisite Grapher is a Java tool that plans an efficient course order for the UW Tacoma Bachelor of
Science in Computer Science and Systems. It models course prerequisites as a directed acyclic graph (DAG) and checks
every CSV file for circular prerequisites with a linear-time depth-first search. A topological sort then orders
the courses: those that unlock the most other courses go first, and courses that unlock nothing go last. The full
degree plan is saved as a [Mermaid](https://mermaid.js.org/) diagram with each subject in its own color.

## Example

`java -jar target/course-grapher.jar data/CompleteDegreeBSCSS.csv` plans the whole degree:

```text
Complete Degree BSCSS: 44 courses, no circular prerequisites.

Efficient course order (courses that unlock the most come first):
   1. High School Math Placement  (unlocks 24)
   2. TMATH 115  (unlocks 23)
   3. TMATH 116  (unlocks 22)
   4. TMATH 124  (unlocks 19)
   5. TMATH 125  (unlocks 18)
   6. TCSS 142  (unlocks 16)
   7. TCSS 143  (unlocks 15)
   8. Lab Based Science Except Astronomy  (unlocks 14)
   9. CSS Major  (unlocks 13)
  10. TCSS 305  (unlocks 8)
  11. TCSS 321  (unlocks 8)
  12. TCSS 342  (unlocks 7)
  13. TCSS 371  (unlocks 6)
  14. TMATH 126  (unlocks 5)
  15. TCSS 380  (unlocks 4)
  16. TCSS 372  (unlocks 4)
  17. 5 Credits of 300- or 400-level TCSS elective  (unlocks 4)
  18. 5 Credits of 400-level TCSS elective  (unlocks 4)
  19. TCSS 325  (unlocks 3)
  20. TCSS 343  (unlocks 3)
  21. TCSS 360  (unlocks 3)
  22. TCSS 422  (unlocks 3)
  23. TMATH 208  (unlocks 3)
  24. TMATH 390  (unlocks 3)
  25. 5 Credits Additional Writing  (unlocks 3)
  26. 5 Credits Arts and Humanities  (unlocks 3)
  27. 5 Credits Social Sciences  (unlocks 3)
  28. 1st Lab Based Science Course  (unlocks 3)
  29. 5 Credits Approved design elective  (unlocks 3)
  30. 5 More Credits of 300- or 400-level TCSS elective  (unlocks 3)
  31. 5 More Credits of 400-level TCSS elective  (unlocks 3)
  32. Core Courses  (unlocks 2)
  33. 5 Credits English Composition  (unlocks 2)
  34. 5 More Credits Additional Writing  (unlocks 2)
  35. 5 Credits Reasoning  (unlocks 2)
  36. 5 Credits Diversity  (unlocks 2)
  37. 5 More Credits Arts and Humanities  (unlocks 2)
  38. 5 More Credits Social Sciences  (unlocks 2)
  39. 2nd Lab Based Science Course  (unlocks 2)
  40. Additional lab based science or an additional 300- or 400-level math course  (unlocks 2)
  41. Senior Electives Complete  (unlocks 2)
  42. General Education Requirements  (unlocks 1)
  43. Program Requirements  (unlocks 1)
  44. Bachelor of Science Computer Science and Systems
```

It also saves the plan as a diagram in `data/CompleteDegreeBSCSS.mmd`. Each node shows its step in the plan:

```mermaid
---
title: "Complete Degree BSCSS"
---
flowchart TD
    High_School_Math_Placement["Step 1: High School Math Placement"]
    TMATH_115["Step 2: TMATH 115"]
    TMATH_116["Step 3: TMATH 116"]
    TMATH_124["Step 4: TMATH 124"]
    TMATH_125["Step 5: TMATH 125"]
    TCSS_142["Step 6: TCSS 142"]
    TCSS_143["Step 7: TCSS 143"]
    Lab_Based_Science_Except_Astronomy["Step 8: Lab Based Science Except Astronomy"]
    CSS_Major["Step 9: CSS Major"]
    TCSS_305["Step 10: TCSS 305"]
    TCSS_321["Step 11: TCSS 321"]
    TCSS_342["Step 12: TCSS 342"]
    TCSS_371["Step 13: TCSS 371"]
    TMATH_126["Step 14: TMATH 126"]
    TCSS_380["Step 15: TCSS 380"]
    TCSS_372["Step 16: TCSS 372"]
    5_Credits_of_300__or_400_level_TCSS_elective["Step 17: 5 Credits of 300- or 400-level TCSS elective"]
    5_Credits_of_400_level_TCSS_elective["Step 18: 5 Credits of 400-level TCSS elective"]
    TCSS_325["Step 19: TCSS 325"]
    TCSS_343["Step 20: TCSS 343"]
    TCSS_360["Step 21: TCSS 360"]
    TCSS_422["Step 22: TCSS 422"]
    TMATH_208["Step 23: TMATH 208"]
    TMATH_390["Step 24: TMATH 390"]
    5_Credits_Additional_Writing["Step 25: 5 Credits Additional Writing"]
    5_Credits_Arts_and_Humanities["Step 26: 5 Credits Arts and Humanities"]
    5_Credits_Social_Sciences["Step 27: 5 Credits Social Sciences"]
    1st_Lab_Based_Science_Course["Step 28: 1st Lab Based Science Course"]
    5_Credits_Approved_design_elective["Step 29: 5 Credits Approved design elective"]
    5_More_Credits_of_300__or_400_level_TCSS_elective["Step 30: 5 More Credits of 300- or 400-level TCSS elective"]
    5_More_Credits_of_400_level_TCSS_elective["Step 31: 5 More Credits of 400-level TCSS elective"]
    Core_Courses["Step 32: Core Courses"]
    5_Credits_English_Composition["Step 33: 5 Credits English Composition"]
    5_More_Credits_Additional_Writing["Step 34: 5 More Credits Additional Writing"]
    5_Credits_Reasoning["Step 35: 5 Credits Reasoning"]
    5_Credits_Diversity["Step 36: 5 Credits Diversity"]
    5_More_Credits_Arts_and_Humanities["Step 37: 5 More Credits Arts and Humanities"]
    5_More_Credits_Social_Sciences["Step 38: 5 More Credits Social Sciences"]
    2nd_Lab_Based_Science_Course["Step 39: 2nd Lab Based Science Course"]
    Additional_lab_based_science_or_an_additional_300__or_400_level_math_course["Step 40: Additional lab based science or an additional 300- or 400-level math course"]
    Senior_Electives_Complete["Step 41: Senior Electives Complete"]
    General_Education_Requirements["Step 42: General Education Requirements"]
    Program_Requirements["Step 43: Program Requirements"]
    Bachelor_of_Science_Computer_Science_and_Systems["Step 44: Bachelor of Science Computer Science and Systems"]

    High_School_Math_Placement --> TMATH_115
    TMATH_115 --> TMATH_116
    TMATH_116 --> TMATH_124
    TMATH_116 --> TCSS_142
    TMATH_124 --> CSS_Major
    TMATH_124 --> TMATH_125
    TMATH_124 --> General_Education_Requirements
    TMATH_125 --> CSS_Major
    TMATH_125 --> TMATH_126
    TMATH_125 --> TMATH_208
    TMATH_125 --> General_Education_Requirements
    TCSS_142 --> CSS_Major
    TCSS_142 --> TCSS_143
    TCSS_142 --> General_Education_Requirements
    TCSS_143 --> CSS_Major
    TCSS_143 --> General_Education_Requirements
    Lab_Based_Science_Except_Astronomy --> CSS_Major
    CSS_Major --> TCSS_305
    CSS_Major --> TCSS_321
    CSS_Major --> TCSS_325
    CSS_Major --> TCSS_371
    TCSS_305 --> TCSS_342
    TCSS_321 --> TCSS_342
    TCSS_342 --> TCSS_343
    TCSS_342 --> TCSS_360
    TCSS_342 --> TCSS_380
    TCSS_371 --> TCSS_372
    TCSS_371 --> TCSS_380
    TMATH_126 --> TMATH_390
    TMATH_126 --> General_Education_Requirements
    TCSS_380 --> TCSS_422
    TCSS_372 --> TCSS_422
    5_Credits_of_300__or_400_level_TCSS_elective --> 5_More_Credits_of_300__or_400_level_TCSS_elective
    5_Credits_of_400_level_TCSS_elective --> 5_More_Credits_of_400_level_TCSS_elective
    TCSS_325 --> Core_Courses
    TCSS_343 --> Core_Courses
    TCSS_360 --> Core_Courses
    TCSS_422 --> Core_Courses
    TMATH_208 --> Core_Courses
    TMATH_390 --> Core_Courses
    5_Credits_Additional_Writing --> 5_More_Credits_Additional_Writing
    5_Credits_Arts_and_Humanities --> 5_More_Credits_Arts_and_Humanities
    5_Credits_Social_Sciences --> 5_More_Credits_Social_Sciences
    1st_Lab_Based_Science_Course --> 2nd_Lab_Based_Science_Course
    5_Credits_Approved_design_elective --> Senior_Electives_Complete
    5_More_Credits_of_300__or_400_level_TCSS_elective --> Senior_Electives_Complete
    5_More_Credits_of_400_level_TCSS_elective --> Senior_Electives_Complete
    Core_Courses --> Program_Requirements
    5_Credits_English_Composition --> General_Education_Requirements
    5_More_Credits_Additional_Writing --> General_Education_Requirements
    5_Credits_Reasoning --> General_Education_Requirements
    5_Credits_Diversity --> General_Education_Requirements
    5_More_Credits_Arts_and_Humanities --> General_Education_Requirements
    5_More_Credits_Social_Sciences --> General_Education_Requirements
    2nd_Lab_Based_Science_Course --> General_Education_Requirements
    Additional_lab_based_science_or_an_additional_300__or_400_level_math_course --> General_Education_Requirements
    Senior_Electives_Complete --> Program_Requirements
    General_Education_Requirements --> Bachelor_of_Science_Computer_Science_and_Systems
    Program_Requirements --> Bachelor_of_Science_Computer_Science_and_Systems

    classDef requirement fill:#fff,stroke:#333,stroke-width:2px,stroke-dasharray:5 5
    class High_School_Math_Placement,Lab_Based_Science_Except_Astronomy,CSS_Major,5_Credits_of_300__or_400_level_TCSS_elective,5_Credits_of_400_level_TCSS_elective,5_Credits_Additional_Writing,5_Credits_Arts_and_Humanities,5_Credits_Social_Sciences,1st_Lab_Based_Science_Course,5_Credits_Approved_design_elective,5_More_Credits_of_300__or_400_level_TCSS_elective,5_More_Credits_of_400_level_TCSS_elective,Core_Courses,5_Credits_English_Composition,5_More_Credits_Additional_Writing,5_Credits_Reasoning,5_Credits_Diversity,5_More_Credits_Arts_and_Humanities,5_More_Credits_Social_Sciences,2nd_Lab_Based_Science_Course,Additional_lab_based_science_or_an_additional_300__or_400_level_math_course,Senior_Electives_Complete,General_Education_Requirements,Program_Requirements,Bachelor_of_Science_Computer_Science_and_Systems requirement
    classDef subject_TMATH fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    class TMATH_115,TMATH_116,TMATH_124,TMATH_125,TMATH_126,TMATH_208,TMATH_390 subject_TMATH
    classDef subject_TCSS fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
    class TCSS_142,TCSS_143,TCSS_305,TCSS_321,TCSS_342,TCSS_371,TCSS_380,TCSS_372,TCSS_325,TCSS_343,TCSS_360,TCSS_422 subject_TCSS
```

## Run it

You need Java 17 or newer and Maven. IntelliJ IDEA includes Maven.

1. Build the jar and run the tests:

	```bash
	mvn package
	```

2. Run the program on a CSV file:

	```bash
	java -jar target/course-grapher.jar data/CompleteDegreeBSCSS.csv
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

Before it plans, the program checks the whole graph for loops with a depth-first search. The search visits each
course once and follows each pair once, so its time grows linearly with the size of the file. It keeps its own
stack instead of calling itself, so a chain of 100,000 courses works as well as a short one.

The plan is a topological sort that uses Kahn's algorithm, so every course comes after all of its prerequisites.
When more than one course is ready, the course that unlocks the most later courses goes first. The count includes
courses it unlocks indirectly, and it counts each course once. Taking those courses first starts the long
prerequisite chains sooner. Ties keep the order of the file, and courses that unlock nothing come last.

The plan does not know which quarters a course is offered in or how many credits fit in a quarter. Check it
against MyPlan before you register.

## Diagram rules

- Each node shows its step in the plan, as in `Step 4: TMATH 124`, so the diagram and the printed plan agree.
- A course code is a subject in capital letters followed by a three-digit number, such as `TCSS 342`. Each course
  code gets the color of its subject. There are six colors. After the sixth subject, the colors repeat.
- Any other name, such as `CSS Major` or `5 Credits Reasoning`, is a requirement. A requirement is white with a
  dashed border.
- Mermaid node IDs allow only letters, digits, and `_`, so the program changes every other character to `_`.
  `TCSS 101` becomes `TCSS_101`. When two names become the same ID, the second one gets a number, as in
  `TCSS_101_2`. A course named `end` gets the ID `n_end`, because Mermaid reserves `end`. Labels always show the
  original name.

## Sample data

The `data` folder holds five datasets for the degree:

| File | Contents |
| --- | --- |
| `data/AdmissionRequirementsBSCSS.csv` | Courses required for admission to the major |
| `data/CoreCoursesBSCSS.csv` | Core courses taken after admission, each linked to the `Core Courses` group |
| `data/GeneralEducationRequirementsBSCSS.csv` | General education credit requirements |
| `data/SeniorElectivesBSCSS.csv` | Senior elective credit requirements |
| `data/CompleteDegreeBSCSS.csv` | The full degree: every row of the other four files, plus links from each group to the degree |

Every prerequisite pair between two TCSS or TMATH courses matches the UW Tacoma course catalog for
[TCSS](https://www.washington.edu/students/crscatt/tcss.html) and
[TMATH](https://www.washington.edu/students/crscatt/tmath.html), checked in December 2026. When the catalog
accepts any one of several courses, the data lists one of them.

## Tests

`mvn test` runs 29 JUnit tests. They cover CSV parsing, loop detection, the plan order, the Mermaid output, and
the command line. Three of them guard the claims above:

- One plans each of the five datasets and checks that every course comes after its prerequisites and that courses
  that unlock nothing come last.
- One checks that `CompleteDegreeBSCSS.csv` holds every row of the other four datasets and ends at the degree.
- One checks and plans a chain of 100,000 courses, then closes it into a loop and expects the loop to be reported.
  The tests run with a 256 MB heap, so this test also fails if planning uses too much memory.

GitHub Actions runs the tests on Java 17 and Java 25 for every pull request and every push to `main`. It then runs
the program on every file in `data`.

## Project layout

```text
Course-Prerequisite-Grapher/
├── data/                       Five CSV datasets for the BS in Computer Science and Systems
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
