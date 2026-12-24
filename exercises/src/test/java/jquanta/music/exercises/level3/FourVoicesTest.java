package jquanta.music.exercises.level3;

import jquanta.music.Chord;
import jquanta.music.Note;
import jquanta.music.VoiceLeading;
import jquanta.music.exercises.level3.FourVoices.Voicing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FourVoicesTest {

    private static final List<Chord> ROW = FourVoices.ROW.chords();
    private static final Voicing LOWEST = new Voicing(48, 52, 55, 60);

    @Test
    public void testHowManyWays() {
        assertEquals("[C, Am, F, Dm, G7, C, F, G7, Am, Dm, G7, C]", ROW.toString());
        assertEquals(List.of(22, 23, 24, 14, 13),
                ROW.subList(0, 5).stream().map(chord -> FourVoices.voicings(chord).size()).toList());
        long rows = 1;
        for (Chord chord : ROW) {
            rows = Math.multiplyExact(rows, FourVoices.voicings(chord).size());
        }
        assertEquals(1_397_115_549_333_504L, rows);
        // At a million rows per second
        assertEquals(44, rows / 1e6 / 3600 / 24 / 365.25, 0.5);
    }

    @Test
    public void testStepByStepAndTheBest() {
        assertEquals(LOWEST, FourVoices.voicings(ROW.getFirst()).getFirst());
        assertEquals(108, FourVoices.movement(FourVoices.stepByStep(ROW, LOWEST)));
        assertEquals(98, FourVoices.movement(FourVoices.best(ROW, (i, voicing) -> i > 0 || voicing.equals(LOWEST))));
        List<Voicing> best = FourVoices.best(ROW, (i, voicing) -> true);
        assertEquals(90, FourVoices.movement(best));
        assertEquals(new Voicing(48, 55, 60, 64), best.getFirst());
    }

    /** The best row follows all rules, also when the library checks it. */
    @Test
    public void testTheBestRowFollowsTheRules() {
        List<Voicing> best = FourVoices.best(ROW, (i, voicing) -> true);
        for (int i = 1; i < best.size(); i++) {
            assertTrue(FourVoices.mayFollow(best.get(i - 1), best.get(i)));
            List<Note> from = FourVoices.notes(best.get(i - 1), ROW.get(i - 1));
            List<Note> to = FourVoices.notes(best.get(i), ROW.get(i));
            VoiceLeading step = new VoiceLeading(from, to);
            assertFalse(step.hasParallelFifthsOrOctaves());
            assertEquals(FourVoices.movement(best.get(i - 1), best.get(i)), step.movement());
        }
    }

    /** For four chords, trying everything gives the same answer. */
    @Test
    public void testTryingEverythingGivesTheSame() {
        List<Chord> four = ROW.subList(0, 4);
        int least = Integer.MAX_VALUE;
        for (Voicing a : FourVoices.voicings(four.get(0))) {
            for (Voicing b : FourVoices.voicings(four.get(1))) {
                for (Voicing c : FourVoices.voicings(four.get(2))) {
                    if (!FourVoices.mayFollow(a, b) || !FourVoices.mayFollow(b, c)) {
                        continue;
                    }
                    for (Voicing d : FourVoices.voicings(four.get(3))) {
                        if (FourVoices.mayFollow(c, d)) {
                            least = Math.min(least, FourVoices.movement(List.of(a, b, c, d)));
                        }
                    }
                }
            }
        }
        assertEquals(least, FourVoices.movement(FourVoices.best(four, (i, voicing) -> true)));
    }

    @Test
    public void testTheRules() {
        // Bass and tenor are a fifth apart, and go to another fifth
        assertTrue(FourVoices.hasParallels(new Voicing(48, 55, 64, 72), new Voicing(50, 57, 65, 74)));
        // If they stay where they are, nothing is wrong
        assertFalse(FourVoices.hasParallels(new Voicing(48, 55, 60, 64), new Voicing(48, 55, 60, 64)));
        Voicing g7 = new Voicing(43, 59, 62, 65);
        assertTrue(FourVoices.leadingNoteGoesHome(g7, new Voicing(48, 60, 64, 67)));
        assertFalse(FourVoices.leadingNoteGoesHome(g7, new Voicing(48, 55, 60, 64)));
    }

    /** The extra challenge: Java finds three voices below a melody. */
    @Test
    public void testUnderAMelody() {
        int[] melody = {67, 69, 69, 69, 71, 72, 72, 71, 72, 69, 71, 72};
        List<Voicing> best = FourVoices.best(ROW, (i, voicing) -> voicing.soprano() == melody[i]);
        assertEquals(92, FourVoices.movement(best));
        // A melody that breaks rule 6: the B at the end goes down
        int[] wrong = {67, 69, 69, 69, 71, 67, 69, 71, 72, 69, 71, 67};
        assertThrows(IllegalArgumentException.class,
                () -> FourVoices.best(ROW, (i, voicing) -> voicing.soprano() == wrong[i]));
    }
}
