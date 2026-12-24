package jquanta.music.exercises.level1;

import jquanta.music.Chord;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.exercises.level1.FourChords.Kind;
import jquanta.music.exercises.level1.FourChords.Triad;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FourChordsTest {

    private static final List<Integer> C_MAJOR = FourChords.scale(FourChords.MIDDLE_C);

    /** The white keys, as on the page. */
    @Test
    public void testTheScale() {
        assertEquals(List.of(60, 62, 64, 65, 67, 69, 71, 72), C_MAJOR.subList(0, 8));
        assertEquals(14, C_MAJOR.size());
    }

    /** The table on the page: 1, 4 and 5 are major, 2, 3 and 6 minor, and 7 is something else. */
    @Test
    public void testTheSevenChords() {
        assertEquals(new Triad(60, 64, 67), FourChords.chord(C_MAJOR, 1));
        assertEquals(new Triad(69, 72, 76), FourChords.chord(C_MAJOR, 6));
        assertEquals(List.of(Kind.MAJOR, Kind.MINOR, Kind.MINOR, Kind.MAJOR, Kind.MAJOR, Kind.MINOR, Kind.OTHER),
                IntStream.rangeClosed(1, 7).mapToObj(number -> FourChords.chord(C_MAJOR, number).kind()).toList());
    }

    /** What you make yourself is the same as what the library has. */
    @Test
    public void testTheLibraryAgrees() {
        Scale scale = Scale.major(PitchClass.C);
        for (int number = 1; number <= 7; number++) {
            Triad mine = FourChords.chord(C_MAJOR, number);
            int[] theirs = Note.midi(scale.chord(number).notes(4));
            assertArrayEquals(theirs, new int[] {mine.low(), mine.middle(), mine.high()});
        }
        List<Chord> four = List.of(scale.chord(1), scale.chord(5), scale.chord(6), scale.chord(4));
        assertEquals(four, Progression.of(scale, "I V vi IV").chords());
    }

    /** All 24 x 24 x 24 x 24 rows. The page says 12,480 of 331,776, so about 1 in 27. */
    @Test
    public void testHowManyRowsFitInOneScale() {
        List<Triad> all = new ArrayList<>();
        for (int low = 60; low < 72; low++) {
            all.add(new Triad(low, low + 4, low + 7));
            all.add(new Triad(low, low + 3, low + 7));
        }
        // Which of the 12 scales fits which chord, as one bit for each scale. That is much faster than the method
        int[] scales = all.stream().mapToInt(chord -> IntStream.range(0, 12)
                .filter(start -> FourChords.isInScale(chord.low(), start) && FourChords.isInScale(chord.middle(), start)
                        && FourChords.isInScale(chord.high(), start)).map(start -> 1 << start).sum()).toArray();
        int fit = 0;
        for (int a : scales) {
            for (int b : scales) {
                for (int c : scales) {
                    for (int d : scales) {
                        fit += (a & b & c & d) != 0 ? 1 : 0;
                    }
                }
            }
        }
        assertEquals(12_480, fit);
        assertEquals(331_776, Math.pow(24, 4));
        assertEquals(27, Math.round(331_776.0 / fit));
    }

    /** The experiment comes close to the exact answer: 3,762 of 100,000. */
    @Test
    public void testTheExperiment() {
        Random random = new Random(1);
        int fit = 0;
        for (int i = 0; i < 100_000; i++) {
            fit += FourChords.fitInOneScale(FourChords.randomRow(random)) ? 1 : 0;
        }
        assertEquals(3762, fit, 300);
    }

    @Test
    public void testFitInOneScale() {
        assertTrue(FourChords.fitInOneScale(List.of(FourChords.chord(C_MAJOR, 1), FourChords.chord(C_MAJOR, 5),
                FourChords.chord(C_MAJOR, 6), FourChords.chord(C_MAJOR, 4))));
        assertFalse(FourChords.fitInOneScale(List.of(new Triad(60, 64, 67), new Triad(66, 70, 73))));
    }

    /** The four chords use all seven notes of the scale, and no other one. */
    @Test
    public void testTheFourChordsUseTheWholeScale() {
        Scale scale = Scale.major(PitchClass.C);
        assertEquals(7, Progression.of(scale, "I V vi IV").chords().stream()
                .flatMap(chord -> chord.notes().stream()).distinct().filter(scale::contains).count());
    }
}
