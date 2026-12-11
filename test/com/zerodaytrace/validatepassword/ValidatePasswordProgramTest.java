package com.zerodaytrace.validatepassword;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * End-to-end tests that launch ValidatePasswordMain in a child JVM with piped
 * stdin, so the real input loop and the process exit status are exercised.
 */
class ValidatePasswordProgramTest {

    private static final long TIMEOUT_SECONDS = 10;

    @TempDir
    Path tempDir;

    @Test
    void exitsWithCode2WhenNoInputIsProvided() throws Exception {
        ProgramResult result = runProgram("");

        assertEquals(2, result.exitCode, result.output);
        assertTrue(result.output.contains("No input received. Exiting."), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    @Test
    void exitsWithCode2WhenInputEndsAfterAnInvalidAttempt() throws Exception {
        ProgramResult result = runProgram("abc\n");

        assertEquals(2, result.exitCode, result.output);
        assertTrue(result.output.contains("Attempts remaining: 2"), result.output);
        assertTrue(result.output.contains("No input received. Exiting."), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    @Test
    void exitsWithCode0ForValidPassword() throws Exception {
        ProgramResult result = runProgram("Passw0rd123\n");

        assertEquals(0, result.exitCode, result.output);
        assertTrue(result.output.contains("Password is valid."), result.output);
        assertTrue(result.output.contains("Password strength: MEDIUM"), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    @Test
    void readsFinalLineWithoutTrailingNewline() throws Exception {
        ProgramResult result = runProgram("Passw0rd123");

        assertEquals(0, result.exitCode, result.output);
        assertTrue(result.output.contains("Password is valid."), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    @Test
    void exitsWithCode1AfterThreeInvalidAttempts() throws Exception {
        ProgramResult result = runProgram("a\nb\nc\n");

        assertEquals(1, result.exitCode, result.output);
        assertTrue(result.output.contains("Too many invalid attempts. Goodbye!"), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    @Test
    void emptyLinesCountAsInvalidAttemptsNotEndOfInput() throws Exception {
        ProgramResult result = runProgram("\n\n\n");

        assertEquals(1, result.exitCode, result.output);
        assertTrue(result.output.contains("Too many invalid attempts. Goodbye!"), result.output);
        assertFalse(result.output.contains("No input received"), result.output);
        assertFalse(result.output.contains("Exception"), result.output);
    }

    private ProgramResult runProgram(String stdin) throws Exception {
        String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = Paths.get(ValidatePasswordMain.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toString();
        File outputFile = tempDir.resolve("output.txt").toFile();

        // JDK 22-24 return a Console even for piped stdin; force the java.base provider so the Scanner path is exercised.
        Process process = new ProcessBuilder(java, "-Djdk.console=java.base", "-cp", classpath, ValidatePasswordMain.class.getName())
                .redirectErrorStream(true)
                .redirectOutput(outputFile)
                .start();
        try (OutputStream programInput = process.getOutputStream()) {
            programInput.write(stdin.getBytes(StandardCharsets.UTF_8));
        }

        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            fail("Program did not exit within " + TIMEOUT_SECONDS + "s. Output:\n" + read(outputFile));
        }
        return new ProgramResult(process.exitValue(), read(outputFile));
    }

    private static String read(File file) throws Exception {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    private static final class ProgramResult {
        final int exitCode;
        final String output;

        ProgramResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }
}
