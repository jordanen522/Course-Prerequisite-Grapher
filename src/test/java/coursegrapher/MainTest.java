package coursegrapher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

    @TempDir
    Path dir;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String typed, String... args) {
        return Main.run(args, new BufferedReader(new StringReader(typed)),
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private Path csv(String name, String contents) throws IOException {
        return Files.writeString(dir.resolve(name), contents);
    }

    private String printed() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String errors() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    void printsThePlanAndSavesTheDiagramNextToTheCsv() throws IOException {
        Path csv = csv("math.csv", "Math Chain\nTMATH 124,TMATH 125\nTMATH 125,TMATH 126\n");

        assertEquals(0, run("", csv.toString()));

        String printed = printed();
        assertTrue(printed.contains("Efficient course order"), printed);
        assertTrue(printed.contains("1. TMATH 124  (unlocks 2)"), printed);
        assertTrue(printed.contains("2. TMATH 125  (unlocks 1)"), printed);
        assertTrue(printed.contains("3. TMATH 126"), printed);
        String diagram = Files.readString(dir.resolve("math.mmd"));
        assertTrue(diagram.contains("TMATH_124[\"Step 1: TMATH 124\"]"), diagram);
        assertTrue(diagram.contains("TMATH_124 --> TMATH_125"), diagram);
    }

    @Test
    void asksAgainUntilTheTypedFileExists() throws IOException {
        Path csv = csv("core.csv", "Core\nTCSS 142,TCSS 143\n");

        assertEquals(0, run(dir.resolve("missing.csv") + "\n" + csv + "\n"));

        assertTrue(printed().contains("No file at"));
        assertTrue(Files.exists(dir.resolve("core.mmd")));
    }

    @Test
    void reportsTheLoopAndWritesNoDiagramWhenPrerequisitesAreCircular() throws IOException {
        Path csv = csv("loop.csv", "Loop\nA,B\nB,A\n");

        assertEquals(1, run("", csv.toString()));

        assertTrue(errors().contains("A -> B -> A"));
        assertFalse(Files.exists(dir.resolve("loop.mmd")));
    }

    @Test
    void neverOverwritesTheInputWhenItIsNotNamedCsv() throws IOException {
        String contents = "Notes\nA,B\n";
        Path notes = csv("notes.mmd", contents);

        assertEquals(0, run("", notes.toString()));

        assertEquals(contents, Files.readString(notes));
        assertTrue(Files.readString(dir.resolve("notes.mmd.mmd")).contains("A --> B"));
    }

    @Test
    void saysWhichFileItCouldNotWrite() throws IOException {
        Path csv = csv("core.csv", "Core\nA,B\n");
        Files.createDirectory(dir.resolve("core.mmd"));

        assertEquals(1, run("", csv.toString()));

        String error = errors();
        assertTrue(error.contains("cannot access") && error.contains("core.mmd"), error);
    }

    @Test
    void failsWhenTheFileGivenAsAnArgumentDoesNotExist() {
        assertEquals(1, run("", dir.resolve("missing.csv").toString()));
        assertTrue(errors().contains("No file at"));
    }

    @Test
    void failsWithAHintWhenTheFileIsNotUtf8() throws IOException {
        Path csv = dir.resolve("excel.csv");
        Files.write(csv, "Title\nCaf\u00e9 101,TCSS 142\n".getBytes(StandardCharsets.ISO_8859_1));

        assertEquals(1, run("", csv.toString()));
        assertTrue(errors().contains("UTF-8"));
    }
}
