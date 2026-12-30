package jquanta.music.exercises.level2;

import jquanta.music.Chord;
import jquanta.music.Progression;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EulersMapTest {

    private static final Scale HOME = Scale.major(C);

    /** The table of step 2, from C up to B. */
    @Test
    public void testTheSharedNotes() {
        assertEquals(List.of(7, 2, 5, 4, 3, 6, 2, 6, 3, 4, 5, 2),
                EulersMap.KEYS.stream().map(key -> EulersMap.sharedNotes(HOME, Scale.major(key))).toList());
    }

    @Test
    public void testTheBridges() {
        assertEquals(Set.of(Chord.major(C), Chord.minor(E), Chord.major(G), Chord.minor(A)),
                new HashSet<>(EulersMap.sharedChords(HOME, Scale.major(G))));
        assertEquals(List.of(), EulersMap.sharedChords(HOME, Scale.major(F_SHARP)));
        // Am is chord vi of C, and ii of G
        assertEquals(6, HOME.degreeOf(Chord.minor(A)).orElseThrow());
        assertEquals(2, Scale.major(G).degreeOf(Chord.minor(A)).orElseThrow());
        assertEquals("[C, F, Am]", Progression.of(HOME, "I IV vi").chords().toString());
        assertEquals("[D7, G]", Progression.of(Scale.major(G), "V7 I").chords().toString());
    }

    /** Every chord has three neighbors, and is a neighbor of them. */
    @Test
    public void testTheNeighbors() {
        assertEquals(24, new HashSet<>(EulersMap.CHORDS).size());
        for (Chord chord : EulersMap.CHORDS) {
            List<Chord> neighbors = EulersMap.neighbors(chord);
            assertEquals(3, neighbors.size());
            assertTrue(neighbors.stream().allMatch(neighbor -> EulersMap.neighbors(neighbor).contains(chord)));
        }
        assertEquals(List.of(Chord.minor(C), Chord.minor(E), Chord.minor(A)), EulersMap.neighbors(Chord.major(C)));
    }

    /** Four steps to F♯, and only B♭m is five steps away. */
    @Test
    public void testTheWalks() {
        assertEquals("[C, Cm, E♭, E♭m, F♯]", EulersMap.walk(Chord.major(C), Chord.major(F_SHARP)).toString());
        List<Chord> other = List.of(Chord.major(C), Chord.minor(A), Chord.major(A), Chord.minor(F_SHARP), Chord.major(F_SHARP));
        for (int i = 1; i < other.size(); i++) {
            assertTrue(EulersMap.neighbors(other.get(i - 1)).contains(other.get(i)));
        }
        assertEquals(List.of(Chord.minor(B_FLAT)), EulersMap.CHORDS.stream()
                .filter(chord -> EulersMap.walk(Chord.major(C), chord).size() - 1 >= 5).toList());
        assertEquals(6, EulersMap.walk(Chord.major(C), Chord.minor(B_FLAT)).size());
        assertEquals(List.of(Chord.major(C)), EulersMap.walk(Chord.major(C), Chord.major(C)));
    }

    /** All 24 chords once, always to a neighbor, and the last one is next to the first one. */
    @Test
    public void testTheBigRound() {
        List<Chord> round = EulersMap.bigRound();
        assertEquals("[C, Am, F, Dm, B♭]", round.subList(0, 5).toString());
        assertEquals(24, round.size());
        assertEquals(24, new HashSet<>(round).size());
        for (int i = 0; i < 24; i++) {
            assertTrue(EulersMap.neighbors(round.get(i)).contains(round.get((i + 1) % 24)));
        }
    }

    /** Step 6: how many chords are 0, 1, 2, 3, 4 and 5 steps away from C. */
    @Test
    public void testHowFarTheChordsAre() {
        long[] count = new long[6];
        for (Chord chord : EulersMap.CHORDS) {
            count[EulersMap.walk(Chord.major(C), chord).size() - 1]++;
        }
        assertArrayEquals(new long[] {1, 3, 6, 8, 5, 1}, count);
    }
}
