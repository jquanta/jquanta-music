package jquanta.music;

/// The name of a note, such as C or F♯, without saying which of the C's of the piano you mean. For that, there is [Note].
///
/// C♯ and D♭ are the same key on a piano, but not the same name. That matters: in a scale, every letter comes once. So
/// `equals` says that they are different, and [#soundsLike] says that they sound the same.
///
/// @param letter     the letter, which is a white key of the piano
/// @param accidental the sign that moves it to another key, or [Accidental#NATURAL]
public record PitchClass(Letter letter, Accidental accidental) {

    /// Checks that nothing is missing.
    public PitchClass {
        if (letter == null || accidental == null) {
            throw new IllegalArgumentException("The name of a note needs a letter and an accidental, such as F and SHARP.");
        }
    }

    /// The note C.
    public static final PitchClass C = new PitchClass(Letter.C, Accidental.NATURAL);
    /// The note C♯. It sounds like D♭.
    public static final PitchClass C_SHARP = new PitchClass(Letter.C, Accidental.SHARP);
    /// The note D♭. It sounds like C♯.
    public static final PitchClass D_FLAT = new PitchClass(Letter.D, Accidental.FLAT);
    /// The note D.
    public static final PitchClass D = new PitchClass(Letter.D, Accidental.NATURAL);
    /// The note D♯. It sounds like E♭.
    public static final PitchClass D_SHARP = new PitchClass(Letter.D, Accidental.SHARP);
    /// The note E♭. It sounds like D♯.
    public static final PitchClass E_FLAT = new PitchClass(Letter.E, Accidental.FLAT);
    /// The note E.
    public static final PitchClass E = new PitchClass(Letter.E, Accidental.NATURAL);
    /// The note F.
    public static final PitchClass F = new PitchClass(Letter.F, Accidental.NATURAL);
    /// The note F♯. It sounds like G♭.
    public static final PitchClass F_SHARP = new PitchClass(Letter.F, Accidental.SHARP);
    /// The note G♭. It sounds like F♯.
    public static final PitchClass G_FLAT = new PitchClass(Letter.G, Accidental.FLAT);
    /// The note G.
    public static final PitchClass G = new PitchClass(Letter.G, Accidental.NATURAL);
    /// The note G♯. It sounds like A♭.
    public static final PitchClass G_SHARP = new PitchClass(Letter.G, Accidental.SHARP);
    /// The note A♭. It sounds like G♯.
    public static final PitchClass A_FLAT = new PitchClass(Letter.A, Accidental.FLAT);
    /// The note A.
    public static final PitchClass A = new PitchClass(Letter.A, Accidental.NATURAL);
    /// The note A♯. It sounds like B♭.
    public static final PitchClass A_SHARP = new PitchClass(Letter.A, Accidental.SHARP);
    /// The note B♭. It sounds like A♯.
    public static final PitchClass B_FLAT = new PitchClass(Letter.B, Accidental.FLAT);
    /// The note B.
    public static final PitchClass B = new PitchClass(Letter.B, Accidental.NATURAL);

    /// How many keys above a C it is, from 0 to 11. So C is 0, and both C♯ and D♭ are 1.
    public int semitonesAboveC() {
        return Math.floorMod(letter.semitonesAboveC() + accidental.semitones(), Interval.OCTAVE.semitones());
    }

    /// Is this the same key of the piano, perhaps with another name? This is true for C♯ and D♭.
    public boolean soundsLike(PitchClass other) {
        return semitonesAboveC() == other.semitonesAboveC();
    }

    /// The note that is this interval higher, with the right name: a major third above D is F♯, and not G♭.
    ///
    /// @throws IllegalArgumentException if its name needs more than two sharps or flats
    public PitchClass plus(Interval interval) {
        return inOctave(4).plus(interval).pitchClass();
    }

    /// The note that is this interval lower.
    ///
    /// @throws IllegalArgumentException if its name needs more than two sharps or flats
    public PitchClass minus(Interval interval) {
        return plus(interval.negate());
    }

    /// The note with this name in one octave of the piano. The C in the middle of the piano starts octave 4.
    public Note inOctave(int octave) {
        return new Note(this, octave);
    }

    /// The name, such as "F♯".
    @Override
    public String toString() {
        return letter.name() + accidental;
    }
}
