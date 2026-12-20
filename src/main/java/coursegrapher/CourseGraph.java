package coursegrapher;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A titled course prerequisite graph. An edge from A to B means A must be finished before B, so B is
 * one of the courses A unlocks. Every CourseGraph is a non-empty directed acyclic graph.
 *
 * @author Jordan Eng
 */
public final class CourseGraph {

    /**
     * One entry in a course plan.
     *
     * @param course the course to take.
     * @param unlockCount how many later courses depend on it, directly or indirectly.
     */
    public record Step(String course, int unlockCount) {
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
    /** Every course, each one after all of the courses it unlocks. */
    private final List<String> finishOrder;

    private CourseGraph(String title, Map<String, Set<String>> unlocks, List<String> finishOrder) {
        this.title = title;
        this.unlocks = unlocks;
        this.finishOrder = finishOrder;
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
            if (columns.length < 2) {
                continue;
            }
            String course = columns[0].strip();
            String next = columns[1].strip();

            if (!course.isEmpty() && !next.isEmpty()) {
                unlocks.computeIfAbsent(course, name -> new LinkedHashSet<>()).add(next);
                unlocks.computeIfAbsent(next, name -> new LinkedHashSet<>());
            }
        }

        if (unlocks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No prerequisite pairs found. Each line after the title should read: prerequisite,course");
        }
        return new CourseGraph(lines.get(0).strip(), unlocks, finishOrder(unlocks));
    }

    private record Visit(String course, Iterator<String> next) {
    }

    /**
     * Depth-first search that rejects any loop. It visits each course and follows each pair once, so it takes
     * linear time. It keeps its own stack, so a long prerequisite chain cannot overflow the call stack.
     */
    private static List<String> finishOrder(Map<String, Set<String>> unlocks) {
        LinkedHashSet<String> finished = new LinkedHashSet<>();
        LinkedHashSet<String> branch = new LinkedHashSet<>();
        Deque<Visit> stack = new ArrayDeque<>();

        for (String start : unlocks.keySet()) {
            if (finished.contains(start)) {
                continue;
            }
            branch.add(start);
            stack.push(new Visit(start, unlocks.get(start).iterator()));

            while (!stack.isEmpty()) {
                Visit visit = stack.peek();
                if (!visit.next().hasNext()) {
                    stack.pop();
                    branch.remove(visit.course());
                    finished.add(visit.course());
                    continue;
                }
                String next = visit.next().next();
                if (branch.contains(next)) {
                    List<String> path = new ArrayList<>(branch);
                    List<String> cycle = new ArrayList<>(path.subList(path.indexOf(next), path.size()));
                    cycle.add(next);
                    throw new CycleException(cycle);
                }
                if (!finished.contains(next)) {
                    branch.add(next);
                    stack.push(new Visit(next, unlocks.get(next).iterator()));
                }
            }
        }
        return List.copyOf(finished);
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
     * Plans an efficient course order with a topological sort, so every course comes after all of its
     * prerequisites. Whenever several courses are ready, the one that unlocks the most later courses goes
     * first, and ties keep file order. Courses that unlock nothing therefore come last.
     *
     * @return one step per course, in the order to take them.
     */
    public List<Step> plan() {
        Map<String, Integer> fileOrder = new HashMap<>();
        Map<String, Integer> prerequisiteCounts = new HashMap<>();
        for (String course : unlocks.keySet()) {
            fileOrder.put(course, fileOrder.size());
            prerequisiteCounts.putIfAbsent(course, 0);
            for (String next : unlocks.get(course)) {
                prerequisiteCounts.merge(next, 1, Integer::sum);
            }
        }
        Map<String, Integer> unlockCounts = unlockCounts(fileOrder, prerequisiteCounts);

        Map<String, Integer> unfinishedPrerequisites = new HashMap<>(prerequisiteCounts);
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

    /**
     * Counts the later courses each course unlocks, directly or indirectly. A course's set of later courses
     * is dropped once every prerequisite of that course has used it, so a long chain needs little memory.
     */
    private Map<String, Integer> unlockCounts(Map<String, Integer> fileOrder,
                                              Map<String, Integer> prerequisiteCounts) {
        Map<String, Integer> counts = new HashMap<>();
        Map<String, BitSet> later = new HashMap<>();
        Map<String, Integer> waitingPrerequisites = new HashMap<>(prerequisiteCounts);

        for (String course : finishOrder) {
            BitSet reachable = new BitSet();
            for (String next : unlocks.get(course)) {
                reachable.set(fileOrder.get(next));
                reachable.or(later.get(next));
                if (waitingPrerequisites.merge(next, -1, Integer::sum) == 0) {
                    later.remove(next);
                }
            }
            counts.put(course, reachable.cardinality());
            if (prerequisiteCounts.get(course) > 0) {
                later.put(course, reachable);
            }
        }
        return counts;
    }
}
