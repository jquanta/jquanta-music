package jquanta.music;

import org.djunits.quantity.Frequency;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NoteTest {

    private static final List<Interval> INTERVALS = List.of(Interval.UNISON, Interval.MINOR_SECOND, Interval.MAJOR_SECOND,
            Interval.MINOR_THIRD, Interval.MAJOR_THIRD, Interval.PERFECT_FOURTH, Interval.PERFECT_FIFTH, Interval.MINOR_SIXTH,
            Interval.MAJOR_SIXTH, Interval.MINOR_SEVENTH, Interval.MAJOR_SEVENTH, Interval.OCTAVE);

    /** The numbers of MIDI: the lowest A of a piano is 21, and the highest C is 108. */
    @Test
    public void testMidi() {
        assertEquals(60, C.inOctave(4).midi());
        assertEquals(69, Note.A4.midi());
        assertEquals(21, A.inOctave(0).midi());
        assertEquals(108, C.inOctave(8).midi());
        assertEquals(59, C_FLAT_4.midi());
        assertArrayEquals(new int[] {60, 64, 67}, Note.midi(Chord.major(C).notes(4)));
    }

    /** A C♭ in octave 4 is the B of octave 3. */
    private static final Note C_FLAT_4 = new PitchClass(Letter.C, Accidental.FLAT).inOctave(4);

    @Test
    public void testNamesAndSounds() {
        assertNotEquals(C_SHARP, D_FLAT);
        assertTrue(C_SHARP.soundsLike(D_FLAT));
        assertFalse(C.soundsLike(D));
        assertTrue(C_FLAT_4.soundsLike(B.inOctave(3)));
        assertEquals(11, C_FLAT_4.pitchClass().semitonesAboveC());
        assertEquals("F♯", F_SHARP.toString());
        assertEquals("B♭3", B_FLAT.inOctave(3).toString());
    }

    @Test
    public void testAnIntervalGivesTheRightName() {
        assertEquals(F_SHARP, D.plus(Interval.MAJOR_THIRD));
        assertEquals(G_FLAT, E_FLAT.plus(Interval.MINOR_THIRD));
        assertEquals(C.inOctave(5), F.inOctave(4).plus(Interval.PERFECT_FIFTH));
        assertEquals(B.inOctave(3), C.inOctave(4).minus(Interval.MINOR_SECOND));
        assertEquals(F, C.minus(Interval.PERFECT_FIFTH));
        assertEquals(C.inOctave(-1), C.inOctave(4).minus(new Interval(35, 60)));
    }

    /** Up and down again brings you back, from every note over every interval. And a note minus a note is that interval. */
    @Test
    public void testNotesAndIntervalsAreOneAlgebra() {
        for (PitchClass name : List.of(C, D_FLAT, D, E_FLAT, E, F, F_SHARP, G, A_FLAT, A, B_FLAT, B)) {
            Note note = name.inOctave(4);
            for (Interval interval : INTERVALS) {
                Note higher = note.plus(interval);
                assertEquals(interval, higher.minus(note));
                assertEquals(interval.negate(), note.minus(higher));
                assertEquals(note, higher.minus(interval));
                assertEquals(note.midi() + interval.semitones(), higher.midi());
            }
        }
    }

    @Test
    public void testIntervalsAdd() {
        assertEquals(Interval.PERFECT_FIFTH, Interval.MAJOR_THIRD.plus(Interval.MINOR_THIRD));
        assertEquals(Interval.OCTAVE, Interval.PERFECT_FIFTH.plus(Interval.PERFECT_FOURTH));
        assertEquals(Interval.MINOR_THIRD, Interval.PERFECT_FIFTH.minus(Interval.MAJOR_THIRD));
        assertEquals(4, Interval.MAJOR_THIRD.negate().size());
        assertEquals("1 step, 2 semitones", Interval.MAJOR_SECOND.toString());
    }

    /** Known values, such as 261.63 Hz for the C in the middle. */
    @Test
    public void testFrequency() {
        assertEquals(440, Note.A4.frequency().getInUnit(Frequency.Unit.Hz), 1e-9);
        assertEquals(880, A.inOctave(5).frequency().getInUnit(Frequency.Unit.Hz), 1e-9);
        assertEquals(261.63, C.inOctave(4).frequency().getInUnit(Frequency.Unit.Hz), 0.005);
    }

    @Test
    public void testOrder() {
        List<Note> notes = List.of(D_FLAT.inOctave(4), C.inOctave(5), C_SHARP.inOctave(4), B.inOctave(3), C.inOctave(4));
        assertEquals(List.of(B.inOctave(3), C.inOctave(4), C_SHARP.inOctave(4), D_FLAT.inOctave(4), C.inOctave(5)),
                notes.stream().sorted().toList());
        assertEquals(notes.stream().sorted(Comparator.reverseOrder()).toList(), notes.stream().sorted().toList().reversed());
    }

    @Test
    public void testWhatCantExist() {
        assertThrows(IllegalArgumentException.class, () -> new Note(null, 4));
        assertThrows(IllegalArgumentException.class, () -> new PitchClass(Letter.C, null));
        // A major third above D♯♯ is F♯♯♯, which has one sharp too many
        PitchClass dDoubleSharp = new PitchClass(Letter.D, Accidental.DOUBLE_SHARP);
        assertThrows(IllegalArgumentException.class, () -> dDoubleSharp.plus(Interval.MAJOR_THIRD));
    }
}
