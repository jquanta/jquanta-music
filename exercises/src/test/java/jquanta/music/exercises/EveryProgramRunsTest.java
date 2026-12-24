package jquanta.music.exercises;

import jquanta.music.exercises.level1.FourChords;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

/**
 * Runs every program of the exercises from start to end, as a student does when the exercise is finished. Each program must
 * finish without an error, within a minute. The tests of each exercise check the answers; this checks that the program
 * around them works too: the printing, the charts and the animations.
 * <p>
 * The windows that the programs open are closed again after each program.
 */
public class EveryProgramRunsTest {

    private static final Duration AT_MOST = Duration.ofMinutes(1);

    @TestFactory
    public Stream<DynamicTest> testEveryProgramRunsToTheEnd() throws IOException, URISyntaxException {
        List<Class<?>> programs = programs();
        Assertions.assertFalse(programs.isEmpty(), "No programs found");
        return programs.stream().map(program -> DynamicTest.dynamicTest(program.getSimpleName(), () -> run(program)));
    }

    /** Runs the main method of this program. What it prints is kept out of the test report. */
    private static void run(Class<?> program) {
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        PrintStream screen = System.out;
        System.setOut(new PrintStream(printed, true, StandardCharsets.UTF_8));
        try {
            Assertions.assertTimeout(AT_MOST, () -> runMain(program), program.getSimpleName() + " takes too long");
        } finally {
            System.setOut(screen);
        }
    }

    private static void runMain(Class<?> program) throws Throwable {
        try {
            program.getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } catch (InvocationTargetException e) {
            // The error of the program itself, not of the way it was started
            throw e.getCause();
        }
    }

    /** Every class of the exercises with a main method. */
    private static List<Class<?>> programs() throws IOException, URISyntaxException {
        Path classes = Path.of(FourChords.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path exercises = classes.resolve("jquanta/music/exercises");
        try (Stream<Path> files = Files.walk(exercises)) {
            return files.map(file -> classes.relativize(file).toString().replace(java.io.File.separatorChar, '/'))
                    .filter(name -> name.endsWith(".class") && !name.contains("$"))
                    .map(name -> name.substring(0, name.length() - ".class".length()).replace('/', '.'))
                    .sorted()
                    .<Class<?>>map(EveryProgramRunsTest::load)
                    .filter(EveryProgramRunsTest::hasMain)
                    .toList();
        }
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean hasMain(Class<?> type) {
        try {
            Method main = type.getMethod("main", String[].class);
            return Modifier.isStatic(main.getModifiers());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    @AfterEach
    public void closeTheWindows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }
}
