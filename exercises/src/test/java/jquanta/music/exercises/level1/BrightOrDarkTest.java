package jquanta.music.exercises.level1;

import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BrightOrDarkTest {

    private static final List<Integer> MAJOR = BrightOrDark.scale(60, BrightOrDark.MAJOR);
    private static final List<Integer> MINOR = BrightOrDark.scale(60, BrightOrDark.MINOR);

    /** The scales that you make with steps are the same as those of the library. */
    @Test
    public void testTheLibraryAgrees() {
        assertEquals(List.of(60, 62, 64, 65, 67, 69, 71, 72), MAJOR);
        for (int number = 1; number <= 7; number++) {
            assertEquals(Scale.major(PitchClass.C).note(number).semitonesAboveC(), MAJOR.get(number - 1) - 60);
            assertEquals(Scale.minor(PitchClass.C).note(number).semitonesAboveC(), MINOR.get(number - 1) - 60);
        }
        assertEquals(List.of(60, 63, 67), List.of(MINOR.get(0), MINOR.get(2), MINOR.get(4)));
        assertEquals(60, new Note(PitchClass.C, 4).midi());
    }

    /** The page says 8 of the 26 notes, and only the notes 3 and 6 of the scale. */
    @Test
    public void testHowManyNotesAreDifferent() {
        assertEquals(26, BrightOrDark.SONG.size());
        assertEquals(8, BrightOrDark.differences(MAJOR, MINOR));
        assertEquals(List.of(3, 6), BrightOrDark.SONG.stream().map(BrightOrDark.Tone::number).distinct()
                .filter(number -> !MAJOR.get(number - 1).equals(MINOR.get(number - 1))).sorted().toList());
        // Three lines of 4 beats, each of them twice
        assertEquals(24, BrightOrDark.song(MAJOR, 160).beats(), 1e-9);
    }

    /** All 1024 ways to toss ten coins: 11 have 9 or 10 right, so 1 in 93. And 176 have 7 or more, so 1 in 6. */
    @Test
    public void testTheChanceToBeLucky() {
        int nine = 0;
        int seven = 0;
        for (int row = 0; row < 1024; row++) {
            nine += Integer.bitCount(row) >= 9 ? 1 : 0;
            seven += Integer.bitCount(row) >= 7 ? 1 : 0;
        }
        assertEquals(93, Math.round(1024.0 / nine));
        assertEquals(6, Math.round(1024.0 / seven));
        assertEquals(1_070, 100_000.0 * nine / 1024, 5);
    }

    @Test
    public void testTheExperiment() {
        Random random = new Random(1);
        int lucky = 0;
        for (int i = 0; i < 100_000; i++) {
            lucky += BrightOrDark.rightByLuck(random) >= 9 ? 1 : 0;
        }
        assertEquals(1_074, lucky, 150);
    }

    /** The extra challenge: the last line uses only the notes 1 and 5, and they are the same in both scales. */
    @Test
    public void testTheLastLineIsNotBrightOrDark() {
        assertEquals(MAJOR.get(0), MINOR.get(0));
        assertEquals(MAJOR.get(4), MINOR.get(4));
    }
}
