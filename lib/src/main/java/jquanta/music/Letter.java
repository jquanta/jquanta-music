package jquanta.music;

/// The seven letters that notes are named after: the white keys of a piano. After B comes C again.
public enum Letter {

    /// Left of the two black keys. Every octave starts with this one.
    C(0),
    /// Between the two black keys.
    D(2),
    /// Right of the two black keys. There is no black key between E and F.
    E(4),
    /// Left of the three black keys.
    F(5),
    /// Between the first two of the three black keys.
    G(7),
    /// Between the last two of the three black keys. An orchestra tunes to an A.
    A(9),
    /// Right of the three black keys. There is no black key between B and C.
    B(11);

    private final int semitones;

    Letter(int semitones) {
        this.semitones = semitones;
    }

    /// How many keys this white key is to the right of the C, if you count the black ones too.
    public int semitonesAboveC() {
        return semitones;
    }

    /// The letter that is this many letters further. After B, it starts again at C.
    ///
    /// @param letters how many letters further. Less than 0 goes back
    public Letter plus(int letters) {
        return values()[Math.floorMod(ordinal() + letters, values().length)];
    }
}
