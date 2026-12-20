package coursegrapher;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.CharacterCodingException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Command-line entry point. Reads a prerequisite CSV, prints an efficient course order, and saves the plan
 * as a Mermaid diagram next to the CSV, with a {@code .csv} extension replaced by {@code .mmd} and any other
 * name followed by {@code .mmd}, so the diagram never overwrites its input.
 *
 * <p>Usage: {@code java -jar course-grapher.jar data/CoreCoursesBSCSS.csv}. With no argument it asks
 * for a file name.
 *
 * @author Jordan Eng
 */
public final class Main {

    private Main() {
    }

    /**
     * Runs the program and exits with status 0 on success or 1 on any error.
     *
     * @param args an optional CSV file path.
     */
    public static void main(String[] args) {
        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
        System.exit(run(args, keyboard, System.out, System.err));
    }

    static int run(String[] args, BufferedReader in, PrintStream out, PrintStream err) {
        try {
            Path csv = args.length > 0 ? existingFile(args[0]) : askForFile(in, out);
            CourseGraph graph = CourseGraph.parse(Files.readAllLines(csv));

            String name = csv.getFileName().toString();
            Path diagram = csv.resolveSibling(name.replaceFirst("(?i)\\.csv$", "") + ".mmd");
            Files.writeString(diagram, MermaidDiagram.render(graph));

            printPlan(graph, out);
            out.println();
            out.println("Diagram saved to " + diagram + ". Paste it into https://mermaid.live to see it.");
            return 0;
        } catch (CharacterCodingException e) {
            err.println("Error: the file is not UTF-8 text. In Excel, save it as \"CSV UTF-8\".");
            return 1;
        } catch (FileSystemException e) {
            String reason = e.getReason() != null ? e.getReason() : e.getClass().getSimpleName();
            err.println("Error: cannot access " + e.getFile() + " (" + reason + ")");
            return 1;
        } catch (IOException | IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private static Path existingFile(String name) throws FileNotFoundException {
        File file = new File(name.strip());
        if (!file.isFile()) {
            throw new FileNotFoundException("No file at " + file);
        }
        return file.toPath();
    }

    private static Path askForFile(BufferedReader in, PrintStream out) throws IOException {
        while (true) {
            out.print("CSV file: ");
            out.flush();
            String answer = in.readLine();
            if (answer == null) {
                throw new EOFException("No file given.");
            }
            try {
                return existingFile(answer);
            } catch (FileNotFoundException e) {
                out.println(e.getMessage() + ". Try again, e.g. data/CoreCoursesBSCSS.csv");
            }
        }
    }

    private static void printPlan(CourseGraph graph, PrintStream out) {
        out.println(graph.title() + ": " + graph.courses().size() + " courses, no circular prerequisites.");
        out.println();
        out.println("Efficient course order (courses that unlock the most come first):");

        int number = 1;
        for (CourseGraph.Step step : graph.plan()) {
            String unlocked = step.unlockCount() > 0 ? "  (unlocks " + step.unlockCount() + ")" : "";
            out.printf("%4d. %s%s%n", number++, step.course(), unlocked);
        }
    }
}
