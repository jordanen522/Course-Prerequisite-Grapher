package coursegrapher;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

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

    private static List<String> courseOrder(CourseGraph graph) {
        return graph.plan().stream().map(CourseGraph.Step::course).toList();
    }

    /* -------------------- Reading the CSV -------------------- */

    @Test
    void firstLineIsTheTitle() {
        assertEquals("Math Chain", parse("Math Chain", "TMATH 124,TMATH 125").title());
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
    void trimsNamesAndSkipsBlankOrMalformedRows() {
        CourseGraph graph = parse("  Title  ", "", "   ", "  A , B  ", "lonely", ",B", "A,", "A,C,extra column");

        assertEquals("Title", graph.title());
        assertEquals(List.of("A", "B", "C"), List.copyOf(graph.courses()));
        assertEquals(Set.of("B", "C"), graph.unlocks("A"));
    }

    @Test
    void duplicateRowsCountOnce() {
        assertEquals(1, parse("t", "A,B", "A,B").unlocks("A").size());
    }

    @Test
    void callersCannotChangeTheGraphAfterItIsChecked() {
        CourseGraph graph = parse("t", "A,B");

        assertThrows(UnsupportedOperationException.class, () -> graph.unlocks("B").add("A"));
        assertThrows(UnsupportedOperationException.class, () -> graph.courses().remove("A"));
    }

    @Test
    void rejectsFilesWithNoPrerequisitePairs() {
        assertThrows(IllegalArgumentException.class, () -> parse());
        assertThrows(IllegalArgumentException.class, () -> parse("Only a title"));
        assertThrows(IllegalArgumentException.class, () -> parse("Title", "no commas here"));
    }

    /* -------------------- Cycle detection -------------------- */

    static Stream<Arguments> cyclicData() {
        return Stream.of(
                arguments("a course that requires itself", List.of("A,A"), Set.of("A")),
                arguments("two courses", List.of("A,B", "B,A"), Set.of("A", "B")),
                arguments("three courses", List.of("A,B", "B,C", "C,A"), Set.of("A", "B", "C")),
                arguments("five courses", List.of("A,B", "B,C", "C,D", "D,E", "E,A"), Set.of("A", "B", "C", "D", "E")),
                arguments("a loop behind an acyclic entry course", List.of("Z,A", "A,B", "B,C", "C,A"), Set.of("A", "B", "C")),
                arguments("a loop through a diamond", List.of("A,B", "A,C", "B,D", "C,D", "D,A"), Set.of("A", "B", "D")),
                arguments("a loop in one of two components", List.of("X,Y", "A,B", "B,C", "C,A"), Set.of("A", "B", "C")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cyclicData")
    void reportsTheLoopWhenPrerequisitesAreCircular(String shape, List<String> rows, Set<String> loopCourses) {
        CourseGraph.CycleException error = assertThrows(CourseGraph.CycleException.class, () -> withRows(rows));
        List<String> cycle = error.cycle();

        assertEquals(cycle.get(0), cycle.get(cycle.size() - 1), "The loop should end where it starts.");
        assertEquals(loopCourses, Set.copyOf(cycle));
        for (int i = 0; i + 1 < cycle.size(); i++) {
            String row = cycle.get(i) + "," + cycle.get(i + 1);
            assertTrue(rows.contains(row), "Every step of the reported loop should be a row in the file: " + row);
        }
    }

    static Stream<Arguments> acyclicData() {
        return Stream.of(
                arguments("a diamond", List.of("A,B", "A,C", "B,D", "C,D")),
                arguments("a shortcut next to a longer path", List.of("A,B", "B,C", "A,C")),
                arguments("two separate chains", List.of("A,B", "X,Y")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("acyclicData")
    void acceptsDataWithoutLoops(String shape, List<String> rows) {
        assertDoesNotThrow(() -> withRows(rows));
    }

    /* -------------------- Course plan -------------------- */

    @Test
    void readyCoursesThatUnlockMoreComeFirstAndTiesKeepFileOrder() {
        // A unlocks X. B unlocks C, which unlocks D, which unlocks E.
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

    static List<Path> shippedDatasets() throws IOException {
        try (Stream<Path> files = Files.list(Path.of("data"))) {
            return files.filter(file -> file.toString().endsWith(".csv")).sorted().toList();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("shippedDatasets")
    void everyShippedDatasetGetsAValidPlan(Path csv) throws IOException {
        CourseGraph graph = CourseGraph.parse(Files.readAllLines(csv));
        List<String> order = courseOrder(graph);

        assertEquals(Set.copyOf(graph.courses()), Set.copyOf(order), "Every course should be planned.");
        assertEquals(graph.courses().size(), order.size(), "No course should be planned twice.");
        for (String course : graph.courses()) {
            for (String next : graph.unlocks(course)) {
                assertTrue(order.indexOf(course) < order.indexOf(next), course + " should come before " + next);
            }
        }
        int firstLeaf = order.indexOf(order.stream().filter(c -> graph.unlocks(c).isEmpty()).findFirst().orElseThrow());
        for (String course : order.subList(firstLeaf, order.size())) {
            assertTrue(graph.unlocks(course).isEmpty(), "Courses that unlock nothing should come last: " + course);
        }
    }
}
