package jquanta.music.exercises.level2;

import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.PitchClass;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GoingHomeTest {

    private static Chord seventh(PitchClass root) {
        return new Chord(root, ChordQuality.DOMINANT_SEVENTH);
    }

    /** The table of step 2: G is home, B and F are one key away, and D two. */
    @Test
    public void testHowFarIsHome() {
        assertEquals(List.of(G, B, D, F), GoingHome.G7.notes());
        assertEquals(List.of(0, 1, 2, 1), GoingHome.G7.notes().stream().map(GoingHome::distanceToHome).toList());
    }

    /** Of the seven chords, only the last one has a tritone. */
    @Test
    public void testTheHiddenPair() {
        assertEquals(List.of(new Chord(B, ChordQuality.DIMINISHED)),
                GoingHome.KEY.chords().stream().filter(GoingHome::hasTritone).toList());
        assertTrue(GoingHome.hasTritone(GoingHome.G7));
        // F and B is the only pair in the scale that is 6 keys apart
        List<PitchClass> notes = GoingHome.KEY.notes();
        assertEquals(2, notes.stream().flatMap(one -> notes.stream().filter(other -> GoingHome.distance(one, other) == 6))
                .count());
        assertEquals(6, GoingHome.distance(F, B));
    }

    /** The table of step 4. */
    @Test
    public void testThePull() {
        assertEquals(List.of(0, 1, 1, 1, 1, 0, 3), GoingHome.KEY.chords().stream().map(GoingHome::pull).toList());
        assertEquals(3, GoingHome.pull(GoingHome.G7));
    }

    /** The extra challenges: D♭7 has the same pair, and E7 leads to A minor. */
    @Test
    public void testTheExtraChallenges() {
        List<Chord> withThePair = Stream.of(C, D_FLAT, D, E_FLAT, E, F, G_FLAT, G, A_FLAT, A, B_FLAT, B)
                .map(GoingHomeTest::seventh).filter(chord -> chord.hasSoundOf(F) && chord.hasSoundOf(B)).toList();
        assertEquals(List.of(seventh(D_FLAT), seventh(G)), withThePair);
        assertEquals(5, GoingHome.pull(seventh(D_FLAT)));
        assertTrue(seventh(D_FLAT).notes().stream().allMatch(note -> GoingHome.distanceToHome(note) == 1));
        assertEquals(3, GoingHome.pull(seventh(E), Chord.minor(A)));
        assertTrue(seventh(E).hasSoundOf(G_SHARP));
        assertFalse(jquanta.music.Scale.minor(A).contains(G_SHARP));
    }

    /** The notes in the program are in their chords, and B and F go where the page says. */
    @Test
    public void testTheNotesOfTheProgram() {
        assertEquals(List.of(43, 62, 65, 71), GoingHome.G_SEVENTH.notes().stream().map(note -> note.midi()).toList());
        assertEquals(List.of(48, 60, 64, 72), GoingHome.END.notes().stream().map(note -> note.midi()).toList());
        assertEquals(List.of(48, 64, 67, 72), GoingHome.START.notes().stream().map(note -> note.midi()).toList());
        assertEquals(List.of(41, 65, 69, 72), GoingHome.F_MAJOR.notes().stream().map(note -> note.midi()).toList());
    }
}
