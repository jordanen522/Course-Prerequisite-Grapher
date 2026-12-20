package coursegrapher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A titled course prerequisite graph. An edge from A to B means A must be finished before B, so B is
 * one of the courses A unlocks. Every CourseGraph is a non-empty directed acyclic graph, because
 * {@link #parse} is the only way to build one and it rejects anything else.
 *
 * @author Jordan Eng
 */
public final class CourseGraph {

    /**
     * One entry in a course plan.
     *
     * @param course the course to take.
     * @param unlocks how many later courses depend on it, directly or indirectly.
     */
    public record Step(String course, int unlocks) {
    }

    /** Thrown when the prerequisites loop back on themselves, so no course order exists. */
    public static final class CycleException extends IllegalArgumentException {

        private final List<String> cycle;

        CycleException(List<String> cycle) {
            super("Circular prerequisites: " + String.join(" -> ", cycle));
            this.cycle = List.copyOf(cycle);
        }

        /**
         * Returns the courses on the loop.
         *
         * @return the loop in prerequisite order, starting and ending with the same course.
         */
        public List<String> cycle() {
            return cycle;
        }
    }

    private final String title;
    private final Map<String, Set<String>> unlocks;

    private CourseGraph(String title, Map<String, Set<String>> unlocks) {
        this.title = title;
        this.unlocks = unlocks;
    }

    /**
     * Builds a graph from the lines of a CSV file. The first line is the title. Every later line is a
     * {@code prerequisite,course} pair. Names are trimmed, duplicate pairs count once, and lines without
     * two non-blank names are skipped.
     *
     * @param lines the lines of the file.
     * @return the graph, with courses in the order they first appear.
     * @throws CycleException if the prerequisites loop back on themselves.
     * @throws IllegalArgumentException if there are no prerequisite pairs.
     */
    public static CourseGraph parse(List<String> lines) {
        Map<String, Set<String>> unlocks = new LinkedHashMap<>();

        for (String line : lines.subList(Math.min(1, lines.size()), lines.size())) {
            String[] columns = line.split(",");
            String course = columns.length < 2 ? "" : columns[0].strip();
            String next = columns.length < 2 ? "" : columns[1].strip();

            if (!course.isEmpty() && !next.isEmpty()) {
                unlocks.computeIfAbsent(course, name -> new LinkedHashSet<>()).add(next);
                unlocks.computeIfAbsent(next, name -> new LinkedHashSet<>());
            }
        }

        if (unlocks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No prerequisite pairs found. Each line after the title should read: prerequisite,course");
        }

        Set<String> finished = new HashSet<>();
        for (String course : unlocks.keySet()) {
            rejectCycles(course, unlocks, new LinkedHashSet<>(), finished);
        }
        return new CourseGraph(lines.get(0).strip(), unlocks);
    }

    /**
     * Depth-first search for a loop. Each course is explored once and each edge followed once, so the
     * whole check is linear in the size of the graph.
     */
    private static void rejectCycles(String course, Map<String, Set<String>> unlocks,
                                     LinkedHashSet<String> path, Set<String> finished) {
        if (path.contains(course)) {
            List<String> branch = new ArrayList<>(path);
            List<String> cycle = new ArrayList<>(branch.subList(branch.indexOf(course), branch.size()));
            cycle.add(course);
            throw new CycleException(cycle);
        }
        if (finished.contains(course)) {
            return;
        }

        path.add(course);
        for (String next : unlocks.get(course)) {
            rejectCycles(next, unlocks, path, finished);
        }
        path.remove(course);
        finished.add(course);
    }

    /**
     * Returns the title from the first line of the file.
     *
     * @return the title.
     */
    public String title() {
        return title;
    }

    /**
     * Returns every course and requirement in the graph.
     *
     * @return the courses in the order they first appear in the file.
     */
    public Set<String> courses() {
        return Collections.unmodifiableSet(unlocks.keySet());
    }

    /**
     * Returns the courses that list the given course as a direct prerequisite.
     *
     * @param course a course in this graph.
     * @return the courses it directly unlocks, in file order.
     */
    public Set<String> unlocks(String course) {
        return Collections.unmodifiableSet(unlocks.get(course));
    }

    /**
     * Orders every course after all of its prerequisites with a topological sort (Kahn's algorithm).
     * Whenever several courses are ready, the one that unlocks the most later courses goes first, and
     * ties keep file order. Courses that unlock nothing therefore come last.
     *
     * @return one step per course, in the order to take them.
     */
    public List<Step> plan() {
        Map<String, Integer> unlockCounts = new HashMap<>();
        Map<String, Integer> fileOrder = new HashMap<>();
        Map<String, Integer> unfinishedPrerequisites = new HashMap<>();
        Map<String, Set<String>> downstream = new HashMap<>();

        for (String course : unlocks.keySet()) {
            unlockCounts.put(course, downstreamOf(course, downstream).size());
            fileOrder.put(course, fileOrder.size());
            unfinishedPrerequisites.putIfAbsent(course, 0);
            for (String next : unlocks.get(course)) {
                unfinishedPrerequisites.merge(next, 1, Integer::sum);
            }
        }

        PriorityQueue<String> ready = new PriorityQueue<>(
                Comparator.<String>comparingInt(unlockCounts::get).reversed().thenComparingInt(fileOrder::get));
        unfinishedPrerequisites.forEach((course, count) -> {
            if (count == 0) {
                ready.add(course);
            }
        });

        List<Step> plan = new ArrayList<>();
        while (!ready.isEmpty()) {
            String course = ready.poll();
            plan.add(new Step(course, unlockCounts.get(course)));
            for (String next : unlocks.get(course)) {
                if (unfinishedPrerequisites.merge(next, -1, Integer::sum) == 0) {
                    ready.add(next);
                }
            }
        }
        return List.copyOf(plan);
    }

    /** Collects every course reachable from the given one, caching each answer in {@code memo}. */
    private Set<String> downstreamOf(String course, Map<String, Set<String>> memo) {
        Set<String> known = memo.get(course);
        if (known != null) {
            return known;
        }

        Set<String> reachable = new HashSet<>();
        for (String next : unlocks.get(course)) {
            reachable.add(next);
            reachable.addAll(downstreamOf(next, memo));
        }
        memo.put(course, reachable);
        return reachable;
    }
}
