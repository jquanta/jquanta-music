package jquanta.music;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScaleTest {

    private static String text(List<?> notes) {
        return notes.stream().map(Object::toString).collect(Collectors.joining(" "));
    }

    @Test
    public void testTheNotesOfScales() {
        assertEquals("C D E F G A B", text(Scale.major(C).notes()));
        assertEquals("G A B C D E F♯", text(Scale.major(G).notes()));
        assertEquals("E♭ F G A♭ B♭ C D", text(Scale.major(E_FLAT).notes()));
        assertEquals("F♯ G♯ A♯ B C♯ D♯ E♯", text(Scale.major(F_SHARP).notes()));
        assertEquals("A B C D E F G", text(Scale.minor(A).notes()));
        assertEquals("A B C D E F G♯", text(new Scale(A, ScaleKind.HARMONIC_MINOR).notes()));
    }

    /** In every scale that can be written, every letter comes once. */
    @Test
    public void testEveryLetterComesOnce() {
        for (PitchClass tonic : List.of(C, D_FLAT, D, E_FLAT, E, F, F_SHARP, G_FLAT, G, A_FLAT, A, B_FLAT, B)) {
            for (ScaleKind kind : ScaleKind.values()) {
                if (tonic.equals(G_FLAT) && kind != ScaleKind.MAJOR) {
                    continue;
                }
                Scale scale = new Scale(tonic, kind);
                assertEquals(7, scale.notes().stream().map(PitchClass::letter).distinct().count(), scale.toString());
            }
        }
    }

    /** Known from every book about harmony: the chords of C major and A minor. */
    @Test
    public void testTheChordsOfAScale() {
        assertEquals("C Dm Em F G Am Bdim", text(Scale.major(C).chords()));
        assertEquals("Am Bdim C Dm Em F G", text(Scale.minor(A).chords()));
        assertEquals("Am Bdim Caug Dm E F G♯dim", text(new Scale(A, ScaleKind.HARMONIC_MINOR).chords()));
        assertEquals("G7", Scale.major(C).seventhChord(5).toString());
        assertEquals("Bm7♭5", Scale.major(C).seventhChord(7).toString());
        assertEquals("G♯dim7", new Scale(A, ScaleKind.HARMONIC_MINOR).seventhChord(7).toString());
    }

    /** Every kind of scale has a chord of three and of four notes on each of its notes. */
    @Test
    public void testEveryDegreeHasChords() {
        for (ScaleKind kind : ScaleKind.values()) {
            Scale scale = new Scale(A, kind);
            for (int degree = 1; degree <= Scale.SIZE; degree++) {
                assertTrue(scale.contains(scale.chord(degree)));
                assertTrue(scale.contains(scale.seventhChord(degree)));
                assertEquals(Optional.of(degree), scale.degreeOf(scale.seventhChord(degree)));
                assertEquals(scale.note(degree), scale.chord(degree).root());
            }
        }
    }

    @Test
    public void testWhatIsNotInAScale() {
        Scale scale = Scale.major(C);
        assertFalse(scale.contains(F_SHARP));
        assertFalse(scale.contains(Chord.major(D)));
        assertEquals(Optional.empty(), scale.degreeOf(Chord.major(D)));
        assertThrows(IllegalArgumentException.class, () -> scale.note(0));
        assertThrows(IllegalArgumentException.class, () -> scale.chord(8));
        assertThrows(IllegalArgumentException.class,
                () -> Scale.major(new PitchClass(Letter.G, Accidental.DOUBLE_SHARP)));
        assertEquals("C major", scale.toString());
    }
}
