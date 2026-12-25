package jquanta.music;

import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VoiceLeadingTest {

    private static final List<Note> C_MAJOR = Chord.major(C).notes(4);

    /** From C to Am, only one voice moves: G goes up to A. */
    @Test
    public void testFromCToAMinorOnlyOneVoiceMoves() {
        VoiceLeading leading = VoiceLeading.smoothest(C_MAJOR, Chord.minor(A));
        assertEquals(List.of(C.inOctave(4), E.inOctave(4), A.inOctave(4)), leading.to());
        assertEquals(2, leading.movement());
        assertEquals(2, leading.voicesThatStay());
        assertEquals(List.of(Interval.UNISON, Interval.UNISON, Interval.MAJOR_SECOND), leading.moves());
    }

    /** From C to G, G stays, C goes down to B and E goes down to D. */
    @Test
    public void testFromCToG() {
        VoiceLeading leading = VoiceLeading.smoothest(C_MAJOR, Chord.major(G));
        assertEquals(List.of(B.inOctave(3), D.inOctave(4), G.inOctave(4)), leading.to());
        assertEquals(3, leading.movement());
        assertEquals(2, leading.largestLeap());
    }

    /** Whatever the two chords are, every note of the second one sounds, and the voices stay in order. */
    @Test
    public void testTheSmoothestWayIsAlwaysTheWholeChord() {
        List<Note> four = List.of(C.inOctave(3), G.inOctave(3), E.inOctave(4), C.inOctave(5));
        for (PitchClass root : Scale.major(A_FLAT).notes()) {
            for (ChordQuality quality : ChordQuality.values()) {
                Chord chord = new Chord(root, quality);
                if (chord.notes().size() > four.size()) {
                    assertThrows(IllegalArgumentException.class, () -> VoiceLeading.smoothest(four, chord));
                    continue;
                }
                List<Note> to = VoiceLeading.smoothest(four, chord).to();
                assertEquals(to.stream().sorted().toList(), to);
                assertTrue(to.stream().map(Note::pitchClass).toList().containsAll(chord.notes()), chord.toString());
            }
        }
    }

    /** A C9 has five notes. Three voices can sing it without the C and the G. */
    @Test
    public void testNotesThatYouChoose() {
        assertEquals(List.of(D.inOctave(4), E.inOctave(4), B_FLAT.inOctave(4)),
                VoiceLeading.smoothest(C_MAJOR, List.of(E, B_FLAT, D)).to());
        assertThrows(IllegalArgumentException.class, () -> VoiceLeading.smoothest(C_MAJOR, List.<PitchClass>of()));
        assertThrows(IllegalArgumentException.class, () -> VoiceLeading.smoothest(C_MAJOR, List.of(C, E, G, B)));
    }

    /** From C to F, the G would go up to A. If it may not, everybody else goes down too. */
    @Test
    public void testOneDirection() {
        List<PitchClass> f = Chord.major(F).notes();
        assertEquals(List.of(C.inOctave(4), F.inOctave(4), A.inOctave(4)), VoiceLeading.smoothest(C_MAJOR, f).to());
        assertEquals(List.of(A.inOctave(3), C.inOctave(4), F.inOctave(4)),
                VoiceLeading.smoothest(C_MAJOR, f, Direction.DOWN).to());
        assertEquals(List.of(C.inOctave(4), F.inOctave(4), A.inOctave(4)),
                VoiceLeading.smoothest(C_MAJOR, f, Direction.UP).to());
    }

    /** All voices one step up: the fifth between C and G stays a fifth, which old composers avoided. */
    @Test
    public void testParallelFifths() {
        assertTrue(new VoiceLeading(C_MAJOR, Chord.minor(D).notes(4)).hasParallelFifthsOrOctaves());
        assertFalse(VoiceLeading.smoothest(C_MAJOR, Chord.major(G)).hasParallelFifthsOrOctaves());
        assertFalse(new VoiceLeading(C_MAJOR, C_MAJOR).hasParallelFifthsOrOctaves(), "Nobody moves");
        assertTrue(new VoiceLeading(List.of(C.inOctave(3), C.inOctave(4)), List.of(D.inOctave(3), D.inOctave(4)))
                .hasParallelFifthsOrOctaves(), "Octaves");
    }

    @Test
    public void testWrongVoices() {
        assertThrows(IllegalArgumentException.class, () -> new VoiceLeading(List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new VoiceLeading(C_MAJOR, List.of(C.inOctave(4))));
        assertThrows(IllegalArgumentException.class,
                () -> VoiceLeading.smoothest(C_MAJOR, new Chord(G, ChordQuality.DOMINANT_SEVENTH)));
        assertThrows(IllegalArgumentException.class, () -> VoiceLeading.smoothest(C_MAJOR.reversed(), Chord.major(G)));
    }
}
