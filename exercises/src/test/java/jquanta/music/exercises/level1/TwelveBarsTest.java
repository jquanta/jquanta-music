package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TwelveBarsTest {

    private static final int[] FIVE = {0, 3, 5, 7, 10};

    /** Step 1: the three chords of the page, and they are C7, F7 and G7. */
    @Test
    public void testTheChords() {
        assertArrayEquals(new int[] {48, 52, 55, 58}, TwelveBars.chord(1));
        assertArrayEquals(new int[] {53, 57, 60, 63}, TwelveBars.chord(4));
        assertArrayEquals(new int[] {55, 59, 62, 65}, TwelveBars.chord(5));
        int[] numbers = {1, 4, 5};
        PitchClass[] roots = {PitchClass.C, PitchClass.F, PitchClass.G};
        for (int i = 0; i < 3; i++) {
            assertEquals(classes(Note.midi(new Chord(roots[i], ChordQuality.DOMINANT_SEVENTH).notes(4))),
                    classes(TwelveBars.chord(numbers[i])));
        }
    }

    private static List<Integer> classes(int[] keys) {
        return Arrays.stream(keys).map(key -> key % 12).sorted().boxed().toList();
    }

    /** Step 2: seven bars with chord 1, three with chord 4 and two with chord 5. One round lasts 24 seconds. */
    @Test
    public void testThePlan() {
        for (int[] row : new int[][] {{1, 7}, {4, 3}, {5, 2}}) {
            assertEquals(row[1], Arrays.stream(TwelveBars.PLAN).filter(number -> number == row[0]).count());
        }
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
        TwelveBars.addBand(sound);
        assertEquals(48, sound.beats(), 1e-9);
        assertEquals(24, sound.beats() * 60 / 120, 1e-9);
    }

    /** Step 3: the bass starts on the lowest key of the chord, an octave lower, and the second note comes late. */
    @Test
    public void testTheBass() {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
        TwelveBars.addBand(sound);
        assertEquals(List.of(36, 48, 52, 55, 58), sound.notesAt(0.5).stream().sorted().toList());
        assertEquals(List.of(40, 48, 52, 55, 58), sound.notesAt(0.8).stream().sorted().toList());
        assertEquals(List.of(41, 53, 57, 60, 63), sound.notesAt(16.1).stream().sorted().toList());
        // 12 chords of 4 notes, and 12 x 8 = 96 notes in the bass
        assertEquals(96, TwelveBars.PLAN.length * TwelveBars.WALK.length);
    }

    /** Step 4: the table on the page. */
    @Test
    public void testWhichNotesFit() {
        int[] major = {0, 2, 4, 5, 7, 9, 11};
        int[] all = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
        int[][] table = {{1, 3, 3, 4}, {4, 3, 3, 4}, {5, 2, 4, 4}};
        for (int[] row : table) {
            int[] chord = TwelveBars.chord(row[0]);
            assertEquals(row[1], TwelveBars.howManyFit(FIVE, chord));
            assertEquals(row[2], TwelveBars.howManyFit(major, chord));
            assertEquals(row[3], TwelveBars.howManyFit(all, chord));
        }
        assertEquals(57, TwelveBars.percentage(FIVE));
        assertEquals(45, TwelveBars.percentage(major));
        assertEquals(33, TwelveBars.percentage(all));
        assertEquals(34, 7 * 3 + 3 * 3 + 2 * 2);
        // The key 75 is not in chord 1, but it is in chord 4. And it is right next to 76, which is in chord 1
        assertTrue(!TwelveBars.fits(75, TwelveBars.chord(1)) && TwelveBars.fits(75, TwelveBars.chord(4)));
        assertTrue(TwelveBars.fits(76, TwelveBars.chord(1)));
    }

    /** Step 5: every phrase takes small steps, and the answer ends at home. */
    @Test
    public void testThePhrases() {
        Random random = new Random(1);
        List<Integer> solo = Arrays.stream(TwelveBars.SOLO).boxed().toList();
        for (int i = 0; i < 1000; i++) {
            int[] keys = TwelveBars.phrase(random);
            assertEquals(9, keys.length);
            for (int j = 1; j < 9; j++) {
                assertTrue(Math.abs(solo.indexOf(keys[j]) - solo.indexOf(keys[j - 1])) <= 1);
            }
            assertEquals(0, TwelveBars.answer(random)[8] % 12);
        }
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
        TwelveBars.addPhrase(sound, 4, TwelveBars.phrase(random));
        assertEquals(23, sound.beats(), 1e-9);
    }

    /** Step 5: of the five notes, only the first one fits in both chord 1 and chord 4. */
    @Test
    public void testTheSameTuneOnAnotherChord() {
        List<Integer> one = Arrays.stream(TwelveBars.SOLO).filter(key -> TwelveBars.fits(key, TwelveBars.chord(1)))
                .boxed().toList();
        List<Integer> four = Arrays.stream(TwelveBars.SOLO).filter(key -> TwelveBars.fits(key, TwelveBars.chord(4)))
                .boxed().toList();
        assertEquals(List.of(72, 79, 82, 84), one);
        assertEquals(List.of(72, 75, 77, 84), four);
    }

    /** Extra challenge: eight notes by chance in chord 1. Do they all fit? */
    @Test
    public void testEightNotesByChance() {
        double five = Math.pow(3 / 5.0, 8);
        double all = Math.pow(4 / 12.0, 8);
        assertEquals(60, 1 / five, 0.5);
        assertEquals(6561, 1 / all, 1e-6);
        assertEquals(110, five / all, 1);
    }

    /** None of the five notes fits in all three chords. But C fits in chords 1 and 4, and G in chord 5. */
    @Test
    public void testNoNoteFitsEverywhere() {
        assertTrue(Arrays.stream(TwelveBars.SOLO).noneMatch(key -> TwelveBars.fits(key, TwelveBars.chord(1))
                && TwelveBars.fits(key, TwelveBars.chord(4)) && TwelveBars.fits(key, TwelveBars.chord(5))));
        assertTrue(TwelveBars.fits(72, TwelveBars.chord(1)) && TwelveBars.fits(72, TwelveBars.chord(4)));
        assertTrue(TwelveBars.fits(79, TwelveBars.chord(5)));
    }
}
