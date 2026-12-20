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
    void rendersTitleNodesEdgesAndSubjectColors() {
        String diagram = render("Core: \"BSCSS\"", "CSS Major,TCSS 305", "TMATH 124,TMATH 125", "TCSS 305,TCSS 342");

        assertEquals("""
                ---
                title: "Core: \\"BSCSS\\""
                ---
                flowchart TD
                    CSS_Major["CSS Major"]
                    TCSS_305["TCSS 305"]
                    TMATH_124["TMATH 124"]
                    TMATH_125["TMATH 125"]
                    TCSS_342["TCSS 342"]

                    CSS_Major --> TCSS_305
                    TCSS_305 --> TCSS_342
                    TMATH_124 --> TMATH_125

                    classDef requirement fill:#fff,stroke:#333,stroke-width:2px,stroke-dasharray:5 5
                    class CSS_Major requirement
                    classDef subject_TCSS fill:#e1f5fe,stroke:#01579b,stroke-width:2px
                    class TCSS_305,TCSS_342 subject_TCSS
                    classDef subject_TMATH fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
                    class TMATH_124,TMATH_125 subject_TMATH
                """, diagram);
    }

    @Test
    void anythingThatIsNotACourseCodeIsARequirement() {
        String diagram = render("t", "5 Credits Reasoning,General Education Requirements", "TMATH 124,TCSS 142");

        assertTrue(diagram.contains("class 5_Credits_Reasoning,General_Education_Requirements requirement"));
        assertTrue(diagram.contains("class TCSS_142 subject_TCSS"));
    }

    @Test
    void idsKeepOnlyLettersDigitsAndUnderscoresAndLabelsKeepTheName() {
        assertTrue(render("t", "TCSS-101 (Intro),B.S. Degree").contains("TCSS_101__Intro_[\"TCSS-101 (Intro)\"]"));
    }

    @Test
    void namesThatCleanUpToTheSameIdGetANumberedSuffix() {
        String diagram = render("t", "TCSS 101,TCSS-101");

        assertTrue(diagram.contains("TCSS_101[\"TCSS 101\"]"));
        assertTrue(diagram.contains("TCSS_101_2[\"TCSS-101\"]"));
        assertTrue(diagram.contains("TCSS_101 --> TCSS_101_2"));
    }

    @Test
    void aCourseNamedEndDoesNotUseMermaidsReservedWord() {
        assertTrue(render("t", "start,end").contains("start --> n_end"));
    }

    @Test
    void quotesInNamesAreEscapedInLabels() {
        assertTrue(render("t", "Intro \"Fun\" Seminar,TCSS 142").contains("[\"Intro #quot;Fun#quot; Seminar\"]"));
    }
}
