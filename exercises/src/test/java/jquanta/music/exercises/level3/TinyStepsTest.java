package jquanta.music.exercises.level3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.visuals.PieceSound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TinyStepsTest {

    private static final List<List<Integer>> CHORDS = TinySteps.chords();

    private static List<List<Integer>> allMoves(int chords) {
        return IntStream.range(1, chords).mapToObj(i -> TinySteps.moves(CHORDS.get(i - 1), CHORDS.get(i))).toList();
    }

    /** Step 1: B for 6 of the 8 beats, and the other two keys are right next to it. */
    @Test
    public void testTheMelodyHardlyMoves() {
        assertEquals(Map.of(71, 6.0, 72, 1.5, 70, 0.5), TinySteps.beatsPerKey(TinySteps.MELODY, 4));
        assertEquals(Set.of(68, 69, 70, 71, 72), TinySteps.beatsPerKey(TinySteps.MELODY, 8).keySet());
    }

    /** Step 1: all the way from the B to the E below it, 7 keys, in 21 bars. */
    @Test
    public void testTheWholeMelody() {
        assertEquals(List.of(71), TinySteps.keys(TinySteps.PRELUDE.bar(TinySteps.MELODY, 1).getFirst()));
        assertEquals(List.of(64), TinySteps.keys(TinySteps.PRELUDE.bar(TinySteps.MELODY, 21).getFirst()));
        assertEquals(25, TinySteps.PRELUDE.bars());
        assertEquals(25, TinySteps.PRELUDE.beatsPerMinute());
    }

    /** Step 2: 23 chords, so 22 changes. The first 18 only go down, and end on the last chord. */
    @Test
    public void testTheLeftHandGoesDown() {
        assertEquals(23, CHORDS.size());
        assertEquals(TinySteps.FIRST, CHORDS.getFirst());
        assertEquals(TinySteps.LAST, CHORDS.getLast());
        assertEquals(TinySteps.LAST, CHORDS.get(18));
        assertTrue(allMoves(19).stream().flatMap(List::stream).allMatch(move -> move <= 0));
        assertEquals(List.of(-1, -2, 0), allMoves(23).getFirst());
    }

    /** Step 2: in 16 of the 22 changes one voice moves, and never more than 2 keys. */
    @Test
    public void testTheStepsAreTiny() {
        assertEquals(16, allMoves(23).stream().filter(m -> m.stream().filter(k -> k != 0).count() == 1).count());
        List<Integer> moves = allMoves(23).stream().flatMap(List::stream).filter(move -> move != 0).toList();
        assertEquals(28, moves.size());
        assertEquals(21, moves.stream().filter(move -> move == -1).count());
        assertEquals(3, moves.stream().filter(move -> move == -2).count());
        assertEquals(4, moves.stream().filter(move -> move == 1).count());
    }

    /** Step 2: the chords before the last one that Chopin only plays once on his way: bar 10. */
    @Test
    public void testWhereTheSlideEnds() {
        List<TimedNotes> bar10 = TinySteps.PRELUDE.bar(TinySteps.LEFT_HAND, 10);
        assertEquals(TinySteps.LAST, TinySteps.keys(bar10.get(2)));
        assertEquals(List.of(47, 52, 57), TinySteps.keys(bar10.get(1)));
    }

    /** Step 3: the melody stays the same in every version, and the left hand changes. */
    @Test
    public void testTheVersions() {
        SimpleSound chopin = TinySteps.version(chord -> chord, 25);
        SimpleSound frozen = TinySteps.version(chord -> TinySteps.FIRST, 25);
        SimpleSound up = TinySteps.version(TinySteps::up, 25);
        // Bar 6 begins at beat 10.5
        assertEquals(List.of(52, 54, 60, 69), chopin.notesAt(10.6).stream().sorted().toList());
        assertEquals(List.of(55, 59, 64, 69), frozen.notesAt(10.6).stream().sorted().toList());
        assertEquals(List.of(58, 64, 68, 69), up.notesAt(10.6).stream().sorted().toList());
        // 12 bars and the upbeat: about a minute, and a quarter of that
        assertEquals(24.5, chopin.beats(), 1e-6);
        assertEquals(58.8, chopin.beats() * 60 / 25, 1e-6);
        assertEquals(14.7, chopin.beats() * 60 / 100, 1e-6);
    }

    /** Step 4: 8 + 8 + 7 = 23 steps, and more than 3 billion orders. There are only 648 chords on the way. */
    @Test
    public void testTheRoutes() {
        Map<List<Integer>, Long> known = new HashMap<>();
        assertEquals(3_155_170_590L, TinySteps.routes(TinySteps.FIRST, 0, known));
        assertEquals(23, TinySteps.moves(TinySteps.LAST, TinySteps.FIRST).stream().mapToInt(k -> k).sum());
        assertEquals(9 * 9 * 8, 648);
        assertEquals(647, known.size());
    }

    /** Step 4, the small example: 1 step for one voice and 1 for another can be done in 2 orders. */
    @Test
    public void testASmallPuzzle() {
        assertEquals(1, TinySteps.routes(List.of(48, 51, 57), 0, new HashMap<>()));
        assertEquals(2, TinySteps.routes(List.of(48, 52, 57), 0, new HashMap<>()));
        assertEquals(6, TinySteps.routes(List.of(48, 52, 58), 0, new HashMap<>()));
    }

    /** Step 5: with the rule there are fewer. */
    @Test
    public void testTheRule() {
        assertEquals(1_889_551_292L, TinySteps.routes(TinySteps.FIRST, 2, new HashMap<>()));
        assertTrue(CHORDS.stream().allMatch(c -> c.get(1) - c.get(0) >= 2 && c.get(2) - c.get(1) >= 2));
    }

    /** Step 5: 24 chords, and each time one voice goes one key down. */
    @Test
    public void testARandomRoute() {
        for (int seed = 0; seed < 50; seed++) {
            List<List<Integer>> route = TinySteps.randomRoute(new Random(seed), 2);
            assertEquals(24, route.size());
            assertEquals(TinySteps.LAST, route.getLast());
            for (int i = 1; i < route.size(); i++) {
                List<Integer> moves = TinySteps.moves(route.get(i - 1), route.get(i));
                assertEquals(-1, moves.stream().mapToInt(k -> k).sum());
                assertTrue(moves.stream().allMatch(k -> k <= 0));
            }
            assertTrue(route.stream().allMatch(c -> c.get(1) - c.get(0) >= 2 && c.get(2) - c.get(1) >= 2));
        }
        // 24 chords of 1 beat, and the upbeat
        assertEquals(24.5, TinySteps.withRoute(TinySteps.randomRoute(new Random(1), 2)).beats(), 1e-6);
    }

    /** Extra challenge: with a simple choice, first all steps of one voice, then of the next, is far too likely. */
    @Test
    public void testFairLuck() {
        // As long as three voices can move, each one has a chance of 1 in 3. After that, 1 in 2
        double oneIn = Math.pow(3, 8) * Math.pow(2, 8);
        assertEquals(1_679_616, oneIn);
        assertEquals(1900, 3_155_170_590L / oneIn, 50);
    }

    /** Extra challenge: in the second half, the slide goes faster. */
    @Test
    public void testTheSecondHalf() {
        assertEquals(leftHand(1, 0), leftHand(13, 0));
        assertEquals(leftHand(2, 0), leftHand(14, 0));
        assertEquals(leftHand(3, 0), leftHand(14, 4));
        assertEquals(leftHand(4, 0), leftHand(15, 4));
        assertEquals(TinySteps.beatsPerKey(TinySteps.MELODY, 3).keySet(), Set.of(71, 72));
        for (int bar = 1; bar <= 3; bar++) {
            assertEquals(TinySteps.PRELUDE.bar(TinySteps.MELODY, bar).stream().map(TinySteps::keys).toList(),
                    TinySteps.PRELUDE.bar(TinySteps.MELODY, bar + 12).stream().map(TinySteps::keys).toList());
        }
    }

    private static List<Integer> leftHand(int bar, int note) {
        return TinySteps.keys(TinySteps.PRELUDE.bar(TinySteps.LEFT_HAND, bar).get(note));
    }

    /** The page says that the whole piece takes a bit more than two minutes. */
    @Test
    public void testHowLongItTakes() {
        assertEquals(128, PieceSound.of(TinySteps.PRELUDE, Instrument.PIANO).beats() * 60 / 25, 1);
    }

    /** The extra challenge: a bass that sinks, and three voices that move only 4 keys together. */
    @Test
    public void testALament() {
        List<List<Integer>> upper = List.of(List.of(57, 61, 64), List.of(57, 61, 64), List.of(57, 60, 65),
                List.of(57, 60, 64), List.of(57, 60, 65), List.of(57, 60, 65));
        // A7, F sharp m7, F, Am, F7 and Dm7: the names of the notes, counted from C
        List<Set<Integer>> chords = List.of(Set.of(9, 1, 4, 7), Set.of(6, 9, 1, 4), Set.of(5, 9, 0),
                Set.of(9, 0, 4), Set.of(5, 9, 0, 3), Set.of(2, 5, 9, 0));
        int moved = 0;
        for (int i = 0; i < 6; i++) {
            Set<Integer> names = new HashSet<>(List.of((55 - i) % 12));
            upper.get(i).forEach(key -> names.add(key % 12));
            assertEquals(chords.get(i), names);
            moved += i == 0 ? 0
                    : TinySteps.moves(upper.get(i - 1), upper.get(i)).stream().mapToInt(Math::abs).sum();
        }
        assertEquals(4, moved);
    }
}
