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
    public void testNotesFrom() {
        assertEquals("[A4, C5, E5, A5]", Chord.minor(A).notesFrom(A.inOctave(4), 4).toString());
        // It doesn't have to start with the root
        assertEquals("[F4, A4, D5, F5]", Chord.minor(D).notesFrom(F.inOctave(4), 4).toString());
        // The D of C9 is above its B♭, but the closest one comes first
        assertEquals("[C4, D4, E4, G4, B♭4, C5]", new Chord(C, ChordQuality.DOMINANT_NINTH).notesFrom(C.inOctave(4), 6).toString());
        // B♯3 is the same key as C4, and gets the name that the chord uses
        assertEquals("[B♯3, E4, G♯4]", new Chord(C_SHARP, ChordQuality.MINOR_MAJOR_SEVENTH).notesFrom(C.inOctave(4), 4)
                .stream().filter(note -> !note.pitchClass().equals(C_SHARP)).toList().toString());
        assertThrows(IllegalArgumentException.class, () -> Chord.minor(A).notesFrom(B.inOctave(4), 4));
        assertThrows(IllegalArgumentException.class, () -> Chord.minor(A).notesFrom(A.inOctave(4), 0));
    }

    @Test
    public void testAChordByItsName() {
        for (PitchClass root : List.of(C, C_SHARP, D_FLAT, E, F_SHARP, B_FLAT, B)) {
            for (ChordQuality quality : ChordQuality.values()) {
                Chord chord = new Chord(root, quality);
                assertEquals(chord, Chord.named(chord.toString()));
            }
        }
        assertEquals(Chord.named("B♭m7♭5"), Chord.named("Bbm7b5"));
        assertEquals(Chord.minor(F_SHARP), Chord.named(" F#m "));
        for (String wrong : List.of("", "H", "am", "Cmajor", "#")) {
            assertThrows(IllegalArgumentException.class, () -> Chord.named(wrong), wrong);
        }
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
        // The last chord of C♯ major starts on a B♯, where some kinds of chords can't be written
        assertEquals("[B♯, D♯, F♯, A♯]", Scale.major(C_SHARP).seventhChord(7).notes().toString());
        assertEquals(ChordQuality.HALF_DIMINISHED_SEVENTH, Scale.major(C_SHARP).seventhChord(7).quality());
        assertEquals(Optional.empty(), Chord.of(List.of(C, D, E)));
        assertEquals(Optional.empty(), Chord.of(List.of()));
    }

    /** The notes that a songbook gives for every kind of chord on a C. */
    @Test
    public void testEveryKindOfChordOnC() {
        String right = """
                C: C E G
                Cm: C E♭ G
                Cdim: C E♭ G♭
                Caug: C E G♯
                Csus2: C D G
                Csus4: C F G
                C5: C G
                C6: C E G A
                Cm6: C E♭ G A
                C6/9: C E G A D
                Cadd9: C E G D
                Cm(add9): C E♭ G D
                C7: C E G B♭
                Cmaj7: C E G B
                Cm7: C E♭ G B♭
                Cm7♭5: C E♭ G♭ B♭
                Cdim7: C E♭ G♭ B♭♭
                Cm(maj7): C E♭ G B
                Cmaj7♯5: C E G♯ B
                C7♯5: C E G♯ B♭
                C7♭5: C E G♭ B♭
                C7sus4: C F G B♭
                C9: C E G B♭ D
                Cmaj9: C E G B D
                Cm9: C E♭ G B♭ D
                C7♭9: C E G B♭ D♭
                C7♯9: C E G B♭ D♯
                C11: C E G B♭ D F
                Cmaj11: C E G B D F
                Cm11: C E♭ G B♭ D F
                Cmaj7♯11: C E G B F♯
                C13: C E G B♭ D F A
                Cmaj13: C E G B D F A
                Cm13: C E♭ G B♭ D F A
                """;
        StringBuilder ours = new StringBuilder();
        for (ChordQuality quality : ChordQuality.values()) {
            Chord chord = new Chord(C, quality);
            ours.append(chord).append(": ")
                    .append(String.join(" ", chord.notes().stream().map(PitchClass::toString).toList())).append("\n");
        }
        assertEquals(right, ours.toString());
    }

    /** The ninth is above the octave, and not next to the root. */
    @Test
    public void testANinthIsHigh() {
        assertEquals(List.of(C.inOctave(3), E.inOctave(3), G.inOctave(3), D.inOctave(4)),
                new Chord(C, ChordQuality.ADDED_NINTH).notes(3));
        assertEquals(A.inOctave(4), new Chord(C, ChordQuality.DOMINANT_THIRTEENTH).notes(3).getLast());
    }

    /** Esus4 and Asus2 have the same notes, but another root. */
    @Test
    public void testTheFirstNoteIsTheRoot() {
        assertEquals("Esus4", Chord.of(List.of(E, A, B)).orElseThrow().toString());
        assertEquals("Asus2", Chord.of(List.of(A, B, E)).orElseThrow().toString());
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
