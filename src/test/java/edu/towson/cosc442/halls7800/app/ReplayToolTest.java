package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayToolTest {

    @TempDir
    Path directory;

    @Test
    void replaysRecordAndPrintsSummaryMapAndRequestedMessages() throws Exception {
        Path recordFile = directory.resolve("run.txt");
        Files.writeString(recordFile,
                new RunRecord(21, Difficulty.UNDERGRADUATE, "Ada", List.of()).toText());
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        int exitCode;
        try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            exitCode = ReplayTool.run(new String[] {recordFile.toString(), "--steps=0", "--map", "--log=0"}, stream);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        assertEquals(0, exitCode);
        assertTrue(text.contains("Adventurer: Ada"));
        assertTrue(text.contains("Actions replayed: 0 of 0"));
        assertTrue(text.contains("The Halls of 7800 - replay"));
        assertTrue(text.contains("Last messages:"));
    }

    @Test
    void reportsUnreadableRunRecordsAsAnError() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int exitCode;
        try (PrintStream stream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            exitCode = ReplayTool.run(new String[] {directory.resolve("missing.txt").toString()}, stream);
        }

        assertEquals(1, exitCode);
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }
}
