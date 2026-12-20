package coursegrapher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renders a {@link CourseGraph} as a <a href="https://mermaid.js.org/syntax/flowchart.html">Mermaid
 * flowchart</a>. Courses are colored by subject, and anything that is not a course code, such as
 * "CSS Major" or "5 Credits Reasoning", is drawn as a white requirement node with a dashed border.
 *
 * @author Jordan Eng
 */
public final class MermaidDiagram {

    private static final List<String> SUBJECT_COLORS = List.of(
            "fill:#e1f5fe,stroke:#01579b",
            "fill:#e8f5e9,stroke:#2e7d32",
            "fill:#fff3e0,stroke:#e65100",
            "fill:#f3e5f5,stroke:#7b1fa2",
            "fill:#f1f8e9,stroke:#558b2f",
            "fill:#fffde7,stroke:#fbc02d");

    private static final String REQUIREMENT_CLASS = "requirement";
    private static final String REQUIREMENT_STYLE = "fill:#fff,stroke:#333,stroke-width:2px,stroke-dasharray:5 5";

    private static final Pattern COURSE_CODE = Pattern.compile("([A-Z][A-Z& ]*?) \\d{3}[A-Z]?");

    private MermaidDiagram() {
    }

    /**
     * Renders the course plan as Mermaid source: a title, then one node per course labeled with its step in
     * {@link CourseGraph#plan()}, then the prerequisite arrows.
     *
     * @param graph the graph to draw.
     * @return Mermaid flowchart source.
     */
    public static String render(CourseGraph graph) {
        List<String> plan = graph.plan().stream().map(CourseGraph.Step::course).toList();
        Map<String, String> ids = nodeIds(graph.courses());
        Map<String, List<String>> idsByClass = new LinkedHashMap<>();
        List<String> lines = new ArrayList<>();

        lines.add("---");
        lines.add("title: \"" + graph.title().replace("\\", "\\\\").replace("\"", "\\\"") + "\"");
        lines.add("---");
        lines.add("flowchart TD");

        for (int step = 1; step <= plan.size(); step++) {
            String course = plan.get(step - 1);
            lines.add("    " + ids.get(course) + "[\"Step " + step + ": " + course.replace("\"", "#quot;") + "\"]");
            idsByClass.computeIfAbsent(styleClass(course), name -> new ArrayList<>()).add(ids.get(course));
        }

        lines.add("");
        for (String course : plan) {
            for (String next : graph.unlocks(course)) {
                lines.add("    " + ids.get(course) + " --> " + ids.get(next));
            }
        }

        lines.add("");
        int subjects = 0;
        for (Map.Entry<String, List<String>> entry : idsByClass.entrySet()) {
            String styleClass = entry.getKey();
            String style = styleClass.equals(REQUIREMENT_CLASS)
                    ? REQUIREMENT_STYLE
                    : SUBJECT_COLORS.get(subjects++ % SUBJECT_COLORS.size()) + ",stroke-width:2px";
            lines.add("    classDef " + styleClass + " " + style);
            lines.add("    class " + String.join(",", entry.getValue()) + " " + styleClass);
        }

        return String.join("\n", lines) + "\n";
    }

    private static String styleClass(String course) {
        Matcher code = COURSE_CODE.matcher(course);
        return code.matches() ? "subject_" + sanitize(code.group(1)) : REQUIREMENT_CLASS;
    }

    private static Map<String, String> nodeIds(Set<String> courses) {
        Map<String, String> ids = new HashMap<>();
        Set<String> taken = new HashSet<>();

        for (String course : courses) {
            String base = sanitize(course);
            // Mermaid reserves lowercase "end", which closes a subgraph.
            if (base.equals("end")) {
                base = "n_end";
            }

            String id = base;
            for (int suffix = 2; !taken.add(id); suffix++) {
                id = base + "_" + suffix;
            }
            ids.put(course, id);
        }
        return ids;
    }

    private static String sanitize(String text) {
        return text.replaceAll("[^A-Za-z0-9_]", "_");
    }
}
