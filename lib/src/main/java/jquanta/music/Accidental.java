package jquanta.music;

/// What a sign behind a letter does: it moves the note to a key at the right or the left. Musicians call this sign an
/// accidental.
public enum Accidental {

    /// Two keys to the left.
    DOUBLE_FLAT(-2, "♭♭"),
    /// One key to the left.
    FLAT(-1, "♭"),
    /// The key of the letter itself.
    NATURAL(0, ""),
    /// One key to the right.
    SHARP(1, "♯"),
    /// Two keys to the right.
    DOUBLE_SHARP(2, "♯♯");

    private final int semitones;
    private final String sign;

    Accidental(int semitones, String sign) {
        this.semitones = semitones;
        this.sign = sign;
    }

    /// How many keys to the right. This is less than 0 for a flat.
    public int semitones() {
        return semitones;
    }

    /// The accidental that moves a note this many keys to the right.
    ///
    /// @throws IllegalArgumentException if it is more than two keys, to the left or to the right
    static Accidental ofSemitones(int semitones) {
        for (Accidental accidental : values()) {
            if (accidental.semitones == semitones) {
                return accidental;
            }
        }
        throw new IllegalArgumentException("That note needs " + Math.abs(semitones) + (semitones < 0 ? " flats" : " sharps")
                + ", and no more than two exist. Start from a simpler note, such as D♭ and not C♯.");
    }

    /// The sign, such as ♯. A natural has none.
    @Override
    public String toString() {
        return sign;
    }
}
