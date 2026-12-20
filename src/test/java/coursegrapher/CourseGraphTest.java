package coursegrapher;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CourseGraphTest {

    private static CourseGraph parse(String... lines) {
        return CourseGraph.parse(List.of(lines));
    }

    private static CourseGraph withRows(List<String> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("Title");
        lines.addAll(rows);
        return CourseGraph.parse(lines);
    }

    private static CourseGraph dataset(String name) throws IOException {
        return CourseGraph.parse(Files.readAllLines(Path.of("data", name)));
    }

    private static List<String> courseOrder(CourseGraph graph) {
        return graph.plan().stream().map(CourseGraph.Step::course).toList();
    }

    private static void assertLoop(List<String> rows, Set<String> loopCourses) {
        CourseGraph.CycleException error = assertThrows(CourseGraph.CycleException.class, () -> withRows(rows));
        List<String> cycle = error.cycle();

        assertEquals(cycle.get(0), cycle.get(cycle.size() - 1), "The loop should end where it starts.");
        assertEquals(loopCourses, Set.copyOf(cycle));
        for (int i = 0; i + 1 < cycle.size(); i++) {
            String row = cycle.get(i) + "," + cycle.get(i + 1);
            assertTrue(rows.contains(row), "Every step of the reported loop should be a row in the file: " + row);
        }
    }

    @Test
    void eachRowMakesTheFirstCourseUnlockTheSecond() {
        CourseGraph graph = parse("t", "TCSS 142,TCSS 143", "TCSS 142,TCSS 305");

        assertEquals(Set.of("TCSS 143", "TCSS 305"), graph.unlocks("TCSS 142"));
        assertEquals(Set.of(), graph.unlocks("TCSS 143"));
    }

    @Test
    void listsCoursesInTheOrderTheyFirstAppear() {
        assertEquals(List.of("B", "C", "A"), List.copyOf(parse("t", "B,C", "A,B").courses()));
    }

    @Test
    void trimsNamesAndSkipsBlankDuplicateOrMalformedRows() {
        CourseGraph graph = parse("  Title  ", "", "   ", "  A , B  ", "lonely", ",B", "A,", "A,C,extra column", "A,B");

        assertEquals("Title", graph.title());
        assertEquals(List.of("A", "B", "C"), List.copyOf(graph.courses()));
        assertEquals(Set.of("B", "C"), graph.unlocks("A"));
        assertEquals(List.of("A", "B", "C"), courseOrder(graph));
    }

    @Test
    void callersCannotChangeTheGraphAfterItIsChecked() {
        CourseGraph graph = parse("t", "A,B");

        assertThrows(UnsupportedOperationException.class, () -> graph.unlocks("B").add("A"));
        assertThrows(UnsupportedOperationException.class, () -> graph.courses().remove("A"));
        assertThrows(UnsupportedOperationException.class, () -> graph.plan().clear());
    }

    @Test
    void rejectsFilesWithNoPrerequisitePairs() {
        assertThrows(IllegalArgumentException.class, () -> parse());
        assertThrows(IllegalArgumentException.class, () -> parse("Only a title"));
        assertThrows(IllegalArgumentException.class, () -> parse("Title", "no commas here"));
    }

    @Test
    void reportsACourseThatRequiresItself() {
        assertLoop(List.of("A,A"), Set.of("A"));
    }

    @Test
    void reportsALoopBetweenTwoCourses() {
        assertLoop(List.of("A,B", "B,A"), Set.of("A", "B"));
    }

    @Test
    void reportsALoopThroughFiveCourses() {
        assertLoop(List.of("A,B", "B,C", "C,D", "D,E", "E,A"), Set.of("A", "B", "C", "D", "E"));
    }

    @Test
    void reportsALoopBehindACourseThatIsNotOnIt() {
        assertLoop(List.of("Z,A", "A,B", "B,C", "C,A"), Set.of("A", "B", "C"));
    }

    @Test
    void reportsALoopThroughADiamond() {
        assertLoop(List.of("A,B", "A,C", "B,D", "C,D", "D,A"), Set.of("A", "B", "D"));
    }

    @Test
    void reportsALoopInOneOfTwoSeparateGroups() {
        assertLoop(List.of("X,Y", "A,B", "B,C", "C,A"), Set.of("A", "B", "C"));
    }

    @Test
    void acceptsDiamondsShortcutsAndSeparateChains() {
        assertDoesNotThrow(() -> withRows(List.of("A,B", "A,C", "B,D", "C,D")));
        assertDoesNotThrow(() -> withRows(List.of("A,B", "B,C", "A,C")));
        assertDoesNotThrow(() -> withRows(List.of("A,B", "X,Y")));
    }

    @Test
    void checksAndPlansAChainTooLongForRecursion() {
        int length = 100_000;
        List<String> rows = new ArrayList<>();
        for (int i = 1; i < length; i++) {
            rows.add("C" + (i - 1) + ",C" + i);
        }

        List<CourseGraph.Step> plan = withRows(rows).plan();
        assertEquals(length, plan.size());
        assertEquals(new CourseGraph.Step("C0", length - 1), plan.get(0));
        assertEquals(new CourseGraph.Step("C" + (length - 1), 0), plan.get(length - 1));

        rows.add("C" + (length - 1) + ",C0");
        List<String> cycle = assertThrows(CourseGraph.CycleException.class, () -> withRows(rows)).cycle();
        assertEquals(length + 1, cycle.size());
        assertEquals("C0", cycle.get(0));
    }

    @Test
    void readyCoursesThatUnlockMoreComeFirstAndTiesKeepFileOrder() {
        CourseGraph graph = parse("t", "A,X", "B,C", "C,D", "D,E");

        assertEquals(List.of(
                new CourseGraph.Step("B", 3),
                new CourseGraph.Step("C", 2),
                new CourseGraph.Step("A", 1),
                new CourseGraph.Step("D", 1),
                new CourseGraph.Step("X", 0),
                new CourseGraph.Step("E", 0)), graph.plan());
    }

    @Test
    void unlockCountsIncludeLaterCoursesOnlyOnce() {
        CourseGraph diamond = parse("t", "A,B", "A,C", "B,D", "C,D");

        assertEquals(new CourseGraph.Step("A", 3), diamond.plan().get(0));
    }

    @Test
    void everyOneOfTheFiveDatasetsGetsAValidPlan() throws IOException {
        List<Path> datasets;
        try (Stream<Path> files = Files.list(Path.of("data"))) {
            datasets = files.filter(file -> file.toString().endsWith(".csv")).sorted().toList();
        }
        assertEquals(5, datasets.size(), "data should hold the five degree datasets: " + datasets);

        for (Path csv : datasets) {
            CourseGraph graph = CourseGraph.parse(Files.readAllLines(csv));
            List<String> order = courseOrder(graph);

            assertEquals(Set.copyOf(graph.courses()), Set.copyOf(order), csv + ": every course should be planned.");
            assertEquals(graph.courses().size(), order.size(), csv + ": no course should be planned twice.");
            for (String course : graph.courses()) {
                for (String next : graph.unlocks(course)) {
                    assertTrue(order.indexOf(course) < order.indexOf(next), csv + ": " + course + " before " + next);
                }
            }
            List<String> leaves = order.stream().filter(course -> graph.unlocks(course).isEmpty()).toList();
            assertEquals(leaves, order.subList(order.size() - leaves.size(), order.size()),
                    csv + ": courses that unlock nothing should come last.");
        }
    }

    @Test
    void completeDegreeHoldsEveryOtherDatasetAndEndsAtTheDegree() throws IOException {
        CourseGraph degree = dataset("CompleteDegreeBSCSS.csv");

        for (String part : List.of("AdmissionRequirementsBSCSS.csv", "CoreCoursesBSCSS.csv",
                "GeneralEducationRequirementsBSCSS.csv", "SeniorElectivesBSCSS.csv")) {
            CourseGraph graph = dataset(part);
            for (String course : graph.courses()) {
                assertTrue(degree.courses().contains(course), part + ": " + course + " is missing");
                assertTrue(degree.unlocks(course).containsAll(graph.unlocks(course)), part + ": a row from " + course);
            }
        }
        List<String> leaves = degree.courses().stream().filter(course -> degree.unlocks(course).isEmpty()).toList();
        assertEquals(List.of("Bachelor of Science Computer Science and Systems"), leaves);
    }
}
