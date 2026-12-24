package jquanta.music;

import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProgressionTest {

    private static final Progression FOUR_CHORDS = Progression.of(Scale.major(C), "I–V–vi–IV");

    @Test
    public void testNumeralsBecomeChords() {
        assertEquals(List.of(Chord.major(C), Chord.major(G), Chord.minor(A), Chord.major(F)), FOUR_CHORDS.chords());
        assertEquals(FOUR_CHORDS, Progression.of(Scale.major(C), "I V vi IV"));
        assertEquals("I V vi IV in C major", FOUR_CHORDS.toString());
        assertEquals("[Dm7, G7, C]", Progression.of(Scale.major(C), "ii7 V7 I").chords().toString());
    }

    /** What you write is what you read back, for every chord of every kind of scale. */
    @Test
    public void testThereAndBackAgain() {
        for (ScaleKind kind : ScaleKind.values()) {
            Scale key = new Scale(A, kind);
            for (int degree = 1; degree <= Scale.SIZE; degree++) {
                Progression both = new Progression(key, List.of(key.chord(degree), key.seventhChord(degree)));
                assertEquals(both, Progression.of(key, String.join(" ", both.numerals())));
            }
        }
        assertEquals(Progression.of(Scale.major(C), "vii°"), Progression.of(Scale.major(C), "vii"));
    }

    @Test
    public void testAnotherKey() {
        assertEquals("[D, A, Bm, G]", FOUR_CHORDS.in(Scale.major(D)).chords().toString());
        assertEquals(FOUR_CHORDS.numerals(), FOUR_CHORDS.in(Scale.major(D)).numerals());
        assertThrows(IllegalArgumentException.class, () -> FOUR_CHORDS.in(Scale.minor(A)));
    }

    @Test
    public void testAWrongChordCantExist() {
        String message = assertThrows(IllegalArgumentException.class,
                () -> Progression.of(Scale.major(C), "I II V")).getMessage();
        assertTrue(message.contains("Dm") && message.contains("ii"), message);
        assertThrows(IllegalArgumentException.class, () -> Progression.of(Scale.major(C), "I VIII"));
        assertThrows(IllegalArgumentException.class, () -> Progression.of(Scale.major(C), ""));
        assertThrows(IllegalArgumentException.class, () -> new Progression(Scale.major(C), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Progression(Scale.major(C), List.of(Chord.major(D))));
    }
}
