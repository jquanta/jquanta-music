package jquanta.music;

import java.util.Collection;
import org.djunits.quantity.Frequency;

/// One note that you can play, such as C4, the C in the middle of the piano.
///
/// The number is the octave. Every octave starts at a C, so after B3 comes C4.
///
/// You can take a note minus a note: that is an [Interval]. You can add an interval to a note: that is a note again. But a
/// note plus a note means nothing, so Java doesn't accept it.
///
/// @param pitchClass its name, such as C
/// @param octave     the octave of the piano
public record Note(PitchClass pitchClass, int octave) implements Comparable<Note> {

    /// Checks that the note has a name.
    public Note {
        if (pitchClass == null) {
            throw new IllegalArgumentException("A note needs a name, such as PitchClass.C.");
        }
    }

    /// The A that orchestras use to tune. It moves the air 440 times per second.
    public static final Note A4 = PitchClass.A.inOctave(4);

    private static final double FREQUENCY_OF_A4 = 440;
    private static final int LETTERS = Letter.values().length;

    /// Its number in MIDI, which every electronic instrument uses: C4 is 60, and every next key is one more.
    public int midi() {
        return (octave + 1) * Interval.OCTAVE.semitones() + pitchClass.letter().semitonesAboveC()
                + pitchClass.accidental().semitones();
    }

    /// The numbers of these notes in MIDI, in the same order. `SimpleSound` of JQuanta Common plays them.
    public static int[] midi(Collection<Note> notes) {
        return notes.stream().mapToInt(Note::midi).toArray();
    }

    /// How often the air moves back and forth per second. All 12 keys of an octave are equally far apart, as on a piano: this
    /// is called equal temperament.
    public Frequency frequency() {
        double octavesAboveA4 = (midi() - A4.midi()) / (double) Interval.OCTAVE.semitones();
        return new Frequency(FREQUENCY_OF_A4 * Math.pow(2, octavesAboveA4), Frequency.Unit.Hz);
    }

    /// The note that is this interval higher, with the right name.
    ///
    /// @throws IllegalArgumentException if its name needs more than two sharps or flats
    public Note plus(Interval interval) {
        int letters = octave * LETTERS + pitchClass.letter().ordinal() + interval.steps();
        Letter letter = Letter.C.plus(letters);
        int newOctave = Math.floorDiv(letters, LETTERS);
        int whiteKey = new Note(new PitchClass(letter, Accidental.NATURAL), newOctave).midi();
        Accidental accidental = Accidental.ofSemitones(midi() + interval.semitones() - whiteKey);
        return new Note(new PitchClass(letter, accidental), newOctave);
    }

    /// The note that is this interval lower.
    ///
    /// @throws IllegalArgumentException if its name needs more than two sharps or flats
    public Note minus(Interval interval) {
        return plus(interval.negate());
    }

    /// The distance from the other note to this one. It is less than 0 if this note is lower.
    public Interval minus(Note other) {
        int steps = (octave - other.octave) * LETTERS + pitchClass.letter().ordinal() - other.pitchClass.letter().ordinal();
        return new Interval(steps, midi() - other.midi());
    }

    /// Is this the same key of the piano, perhaps with another name?
    public boolean soundsLike(Note other) {
        return midi() == other.midi();
    }

    /// Low notes come before high ones. Two names for the same key, such as C♯4 and D♭4, have the order of their letters.
    @Override
    public int compareTo(Note other) {
        int byKey = Integer.compare(midi(), other.midi());
        return byKey != 0 ? byKey : Integer.compare(octave * LETTERS + pitchClass.letter().ordinal(),
                other.octave * LETTERS + other.pitchClass.letter().ordinal());
    }

    /// The name and the octave, such as "C4".
    @Override
    public String toString() {
        return pitchClass.toString() + octave;
    }
}
