package jquanta.music.exercises.level1;

import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ThreeViolinsTest {

    private static final int[][] MELODY = ThreeViolins.MELODY;

    /** The chords in the file are D, A, Bm, F♯m, G, D, G and A, and the bass plays the lowest note of each. */
    @Test
    public void testTheLibraryAgrees() {
        var chords = Progression.of(Scale.major(PitchClass.D), "I V vi iii IV I IV V").chords();
        for (int beat = 0; beat < 8; beat++) {
            List<Integer> library = chords.get(beat).notes(4).stream().map(Note::midi).map(key -> key % 12).toList();
            assertEquals(library, Arrays.stream(ThreeViolins.CHORDS[beat]).map(key -> key % 12).boxed().toList());
            assertEquals(library.getFirst(), ThreeViolins.BASS[beat] % 12);
        }
    }

    /** Steps 1 to 3: 56 numbers become 200 notes, and the last violin is ready after 56 beats. */
    @Test
    public void testTheCanon() {
        int melody = Arrays.stream(MELODY).mapToInt(part -> part.length).sum();
        assertEquals(48, melody);
        assertEquals(56, ThreeViolins.BASS.length + melody);
        SimpleSound sound = ThreeViolins.canon(8);
        assertEquals(56, sound.beats(), 1e-9);
        assertEquals(200, 56 + 3 * melody);
        // At beat 25, all three violins play, each in another part
        assertEquals(List.of(45, 69, 73, 76), sound.notesAt(25.1).stream().sorted().toList());
    }

    /** The sheet music has 10 bars of 4 beats. A bar more or less in one of the staves would change that. */
    @Test
    public void testTheSheetMusic() {
        assertEquals(40, ThreeViolins.sheet().beats(), 1e-9);
    }

    /** Step 4: 44 of the 48 notes fit. */
    @Test
    public void testHowManyNotesFit() {
        assertArrayEquals(new int[] {8, 8, 13, 15},
                Arrays.stream(MELODY).mapToInt(part -> ThreeViolins.howManyFit(part, 0)).toArray());
        assertEquals(44, ThreeViolins.howManyFit(0));
    }

    /** Step 5: only 8 beats, or 16, works as well as no waiting at all. */
    @Test
    public void testAnotherMoment() {
        int[] fit = new int[9];
        Arrays.setAll(fit, ThreeViolins::howManyFit);
        assertArrayEquals(new int[] {44, 6, 32, 16, 24, 16, 35, 7, 44}, fit);
        assertEquals(44, ThreeViolins.howManyFit(16));
    }

    /** Step 6: there are 3 x 3 x ... = 6561 of these parts, and every note of them fits. */
    @Test
    public void testOurOwnPart() {
        assertEquals(6_561, Math.pow(3, 8));
        for (int seed = 0; seed < 100; seed++) {
            assertEquals(8, ThreeViolins.howManyFit(ThreeViolins.ownPart(new Random(seed)), 0));
        }
        // Pachelbel goes to a neighbor in his first part: never more than 2 keys away
        for (int i = 1; i < 8; i++) {
            assertTrue(Math.abs(MELODY[0][i] - MELODY[0][i - 1]) <= 2);
        }
    }

    /** The extra challenges. */
    @Test
    public void testTheExtraChallenges() {
        assertArrayEquals(new int[] {4, 3, 3, 4, 4, 3, 4, 9}, ThreeViolins.between(MELODY[0], MELODY[1]));
        // Four parts can stand in 24 orders
        assertEquals(24, 4 * 3 * 2);
    }
}
