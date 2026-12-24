package jquanta.music;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ChordTest {

    @Test
    public void testNotes() {
        assertEquals(List.of(C, E, G), Chord.major(C).notes());
        assertEquals(List.of(C, E_FLAT, G), Chord.minor(C).notes());
        assertEquals(List.of(G, B, D, F), new Chord(G, ChordQuality.DOMINANT_SEVENTH).notes());
        assertEquals(List.of(A.inOctave(3), C.inOctave(4), E.inOctave(4)), Chord.minor(A).notes(3));
    }

    @Test
    public void testNames() {
        assertEquals("C", Chord.major(C).toString());
        assertEquals("F♯m", Chord.minor(F_SHARP).toString());
        assertEquals("G7", new Chord(G, ChordQuality.DOMINANT_SEVENTH).toString());
    }

    /** Every kind of chord can be found again from its notes. */
    @Test
    public void testFindTheChordFromItsNotes() {
        for (ChordQuality quality : ChordQuality.values()) {
            Chord chord = new Chord(D, quality);
            assertEquals(Optional.of(chord), Chord.of(chord.notes()));
        }
        assertEquals(Optional.empty(), Chord.of(List.of(C, D, E)));
        assertEquals(Optional.empty(), Chord.of(List.of()));
    }

    @Test
    public void testSounds() {
        assertTrue(Chord.major(A).hasSoundOf(D_FLAT));
        assertFalse(Chord.major(A).hasSoundOf(C));
    }

    @Test
    public void testAChordNeedsBothParts() {
        assertThrows(IllegalArgumentException.class, () -> new Chord(null, ChordQuality.MAJOR));
        assertThrows(IllegalArgumentException.class, () -> new Chord(C, null));
    }
}
