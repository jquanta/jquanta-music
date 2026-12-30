package jquanta.music.exercises.level3;

import jquanta.music.Chord;
import jquanta.music.Note;
import jquanta.music.VoiceLeading;
import jquanta.music.exercises.level3.FourVoices.Voicing;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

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

    /** Step 4: how many of the rows follow rules 5 and 6 as well. */
    @Test
    public void testHowManyRowsAreAllowed() {
        assertEquals(4_305_921_680L, allowed(ROW));
        assertEquals(16_366, allowed(ROW.subList(0, 4)));
        assertEquals(170_016, 22 * 23 * 24 * 14);
        assertEquals(21, FourVoices.movement(
                FourVoices.best(ROW.subList(0, 4), (i, voicing) -> i > 0 || voicing.equals(LOWEST))));
        assertEquals(15, FourVoices.movement(FourVoices.best(ROW.subList(0, 4), (i, voicing) -> true)));
    }

    private static long allowed(List<Chord> row) {
        Map<Voicing, Long> rows = new HashMap<>();
        FourVoices.voicings(row.getFirst()).forEach(voicing -> rows.put(voicing, 1L));
        for (Chord chord : row.subList(1, row.size())) {
            Map<Voicing, Long> before = Map.copyOf(rows);
            rows.clear();
            for (Voicing to : FourVoices.voicings(chord)) {
                rows.put(to, before.keySet().stream().filter(from -> FourVoices.mayFollow(from, to))
                        .mapToLong(before::get).sum());
            }
        }
        return rows.values().stream().mapToLong(count -> count).sum();
    }

    /** The extra challenge: without rule 3, the voices move 44 keys, and the bass only 6 of them. */
    @Test
    public void testAFreeBass() {
        List<Voicing> free = FourVoices.freeBass(ROW);
        assertEquals(44, FourVoices.movement(free));
        assertEquals(6, bassMoves(free));
        assertEquals(52, bassMoves(FourVoices.best(ROW, (i, voicing) -> true)));
        for (int i = 1; i < free.size(); i++) {
            assertTrue(FourVoices.mayFollow(free.get(i - 1), free.get(i)));
        }
    }

    private static int bassMoves(List<Voicing> row) {
        return IntStream.range(1, row.size()).map(i -> Math.abs(row.get(i).bass() - row.get(i - 1).bass())).sum();
    }

    private static long altoRepeats(List<Voicing> row) {
        return IntStream.range(1, row.size()).filter(i -> row.get(i).alto() == row.get(i - 1).alto()).count();
    }

    /** The extra challenge: an alto that repeats its note 2 times and not 5, for 6 keys more. */
    @Test
    public void testANicerAlto() {
        assertEquals(5, altoRepeats(FourVoices.best(ROW, (i, voicing) -> true)));
        assertEquals(90, FourVoices.movement(FourVoices.nicerAlto(ROW, 1)));
        assertEquals(90, FourVoices.movement(FourVoices.nicerAlto(ROW, 2)));
        assertEquals(96, FourVoices.movement(FourVoices.nicerAlto(ROW, 3)));
        assertEquals(2, altoRepeats(FourVoices.nicerAlto(ROW, 3)));
    }

    /** For each number of repeats of the alto: the least that the voices can move. Only one of them is the best with 3. */
    @Test
    public void testThereIsNoOtherNicerAlto() {
        Map<Voicing, Map<Integer, Integer>> least = new HashMap<>();
        FourVoices.voicings(ROW.getFirst()).forEach(voicing -> least.put(voicing, Map.of(0, 0)));
        for (Chord chord : ROW.subList(1, ROW.size())) {
            Map<Voicing, Map<Integer, Integer>> before = Map.copyOf(least);
            least.clear();
            for (Voicing to : FourVoices.voicings(chord)) {
                Map<Integer, Integer> here = new TreeMap<>();
                before.forEach((from, rows) -> {
                    if (FourVoices.mayFollow(from, to)) {
                        rows.forEach((repeats, moved) -> here.merge(repeats + (from.alto() == to.alto() ? 1 : 0),
                                moved + FourVoices.movement(from, to), Math::min));
                    }
                });
                least.put(to, here);
            }
        }
        Map<Integer, Integer> all = new TreeMap<>();
        least.values().forEach(rows -> rows.forEach((repeats, moved) -> all.merge(repeats, moved, Math::min)));
        assertEquals(96, all.get(2));
        assertEquals(List.of(2), all.keySet().stream().filter(repeats -> all.get(repeats) + 3 * repeats <= 96 + 6).toList(),
                all.toString());
    }
}
