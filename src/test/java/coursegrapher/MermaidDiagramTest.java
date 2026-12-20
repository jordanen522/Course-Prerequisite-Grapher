package coursegrapher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MermaidDiagramTest {

    private static String render(String... lines) {
        return MermaidDiagram.render(CourseGraph.parse(List.of(lines)));
    }

    @Test
    void drawsThePlanAsNumberedStepsColoredBySubject() {
        String diagram = render("Core: \"BSCSS\"",
                "TMATH 124,TMATH 125", "CSS Major,TCSS 305", "TCSS 305,TCSS 342", "5 Credits Reasoning,TMATH 125");

        assertEquals("""
                ---
                title: "Core: \\"BSCSS\\""
                ---
                flowchart TD
                    CSS_Major["Step 1: CSS Major"]
                    TMATH_124["Step 2: TMATH 124"]
                    TCSS_305["Step 3: TCSS 305"]
                    5_Credits_Reasoning["Step 4: 5 Credits Reasoning"]
                    TMATH_125["Step 5: TMATH 125"]
                    TCSS_342["Step 6: TCSS 342"]

                    CSS_Major --> TCSS_305
                    TMATH_124 --> TMATH_125
                    TCSS_305 --> TCSS_342
                    5_Credits_Reasoning --> TMATH_125

                    classDef requirement fill:#fff,stroke:#333,stroke-width:2px,stroke-dasharray:5 5
                    class CSS_Major,5_Credits_Reasoning requirement
                    classDef subject_TMATH fill:#e1f5fe,stroke:#01579b,stroke-width:2px
                    class TMATH_124,TMATH_125 subject_TMATH
                    classDef subject_TCSS fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
                    class TCSS_305,TCSS_342 subject_TCSS
                """, diagram);
    }

    @Test
    void idsKeepOnlyLettersDigitsAndUnderscoresAndLabelsKeepTheName() {
        assertTrue(render("t", "TCSS-101 (Intro),B.S. Degree").contains("TCSS_101__Intro_[\"Step 1: TCSS-101 (Intro)\"]"));
    }

    @Test
    void namesThatCleanUpToTheSameIdGetANumberedSuffix() {
        String diagram = render("t", "TCSS 101,TCSS-101");

        assertTrue(diagram.contains("TCSS_101[\"Step 1: TCSS 101\"]"));
        assertTrue(diagram.contains("TCSS_101_2[\"Step 2: TCSS-101\"]"));
        assertTrue(diagram.contains("TCSS_101 --> TCSS_101_2"));
    }

    @Test
    void aCourseNamedEndDoesNotUseMermaidsReservedWord() {
        assertTrue(render("t", "start,end").contains("start --> n_end"));
    }

    @Test
    void quotesInNamesAreEscapedInLabels() {
        assertTrue(render("t", "Intro \"Fun\" Seminar,TCSS 142").contains("[\"Step 1: Intro #quot;Fun#quot; Seminar\"]"));
    }
}
