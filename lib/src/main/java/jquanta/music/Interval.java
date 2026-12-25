package jquanta.music;

/// The distance between two notes. You get one if you take a note minus another note, and you can add one to a note.
///
/// It has two numbers. The semitones say how many keys further you are, if you count the black ones too, and that is what you
/// hear. The steps say how many letters further, and that gives the note its right name.
///
/// So `MAJOR_THIRD.plus(MINOR_THIRD)` is a `PERFECT_FIFTH`, just as 4 + 3 = 7 semitones.
///
/// @param steps     how many letters further, such as 2 from C to E
/// @param semitones how many keys further, such as 4 from C to E. This is less than 0 for a lower note
public record Interval(int steps, int semitones) {

    /// The same note again.
    public static final Interval UNISON = new Interval(0, 0);
    /// To the next key, as from E to F.
    public static final Interval MINOR_SECOND = new Interval(1, 1);
    /// Two keys further, as from C to D.
    public static final Interval MAJOR_SECOND = new Interval(1, 2);
    /// Three keys further, as from A to C. It makes a chord minor.
    public static final Interval MINOR_THIRD = new Interval(2, 3);
    /// Four keys further, as from C to E. It makes a chord major.
    public static final Interval MAJOR_THIRD = new Interval(2, 4);
    /// Five keys further, as from C to F.
    public static final Interval PERFECT_FOURTH = new Interval(3, 5);
    /// Six keys further, as from F to B. It sounds the same as a diminished fifth.
    public static final Interval AUGMENTED_FOURTH = new Interval(3, 6);
    /// Six keys further, as from B to F. It sounds the same as an augmented fourth, and is called the tritone too.
    public static final Interval DIMINISHED_FIFTH = new Interval(4, 6);
    /// Seven keys further, as from C to G. Almost every chord has one.
    public static final Interval PERFECT_FIFTH = new Interval(4, 7);
    /// Eight keys further, as from C to G♯.
    public static final Interval AUGMENTED_FIFTH = new Interval(4, 8);
    /// Eight keys further, as from E to C.
    public static final Interval MINOR_SIXTH = new Interval(5, 8);
    /// Nine keys further, as from C to A.
    public static final Interval MAJOR_SIXTH = new Interval(5, 9);
    /// Nine keys further, as from B to A♭.
    public static final Interval DIMINISHED_SEVENTH = new Interval(6, 9);
    /// Ten keys further, as from G to F. It gives a G7 its tension.
    public static final Interval MINOR_SEVENTH = new Interval(6, 10);
    /// Eleven keys further, as from C to B.
    public static final Interval MAJOR_SEVENTH = new Interval(6, 11);
    /// Twelve keys further, to the next note with the same name.
    public static final Interval OCTAVE = new Interval(7, 12);
    /// An octave and one key, as from G to the A♭ above the next G.
    public static final Interval MINOR_NINTH = new Interval(8, 13);
    /// An octave and two keys, as from C to the D above the next C.
    public static final Interval MAJOR_NINTH = new Interval(8, 14);
    /// An octave and three keys, as from E to the F♯♯ above the next E. It sounds the same as an octave and a minor third.
    public static final Interval AUGMENTED_NINTH = new Interval(8, 15);
    /// An octave and five keys, as from C to the F above the next C.
    public static final Interval PERFECT_ELEVENTH = new Interval(10, 17);
    /// An octave and six keys, as from C to the F♯ above the next C.
    public static final Interval AUGMENTED_ELEVENTH = new Interval(10, 18);
    /// An octave and nine keys, as from C to the A above the next C.
    public static final Interval MAJOR_THIRTEENTH = new Interval(12, 21);

    /// Both distances together.
    public Interval plus(Interval other) {
        return new Interval(steps + other.steps, semitones + other.semitones);
    }

    /// This distance without the other one.
    public Interval minus(Interval other) {
        return plus(other.negate());
    }

    /// The same distance in the other direction.
    public Interval negate() {
        return new Interval(-steps, -semitones);
    }

    /// How many semitones two notes are apart, whichever one is higher. So this is never less than 0.
    public int size() {
        return Math.abs(semitones);
    }

    /// The two numbers, such as "2 steps, 4 semitones".
    @Override
    public String toString() {
        return count(steps, "step") + ", " + count(semitones, "semitone");
    }

    private static String count(int number, String what) {
        return number + " " + what + (Math.abs(number) == 1 ? "" : "s");
    }
}
