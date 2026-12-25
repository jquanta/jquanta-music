package jquanta.music.pieces;

/// How the beats of a piece are grouped into bars, such as 3/4 for a waltz: every bar has three beats.
///
/// @param beats    how many beats are in one bar: the upper number
/// @param beatNote which note is one beat: the lower number. It is 4 for a quarter note, and 8 for an eighth
public record Meter(int beats, int beatNote) {

    /// Checks that both numbers can be used.
    public Meter {
        if (beats < 1 || beatNote < 1 || beatNote > 16 || Integer.bitCount(beatNote) != 1) {
            throw new IllegalArgumentException("A meter is two numbers such as 3/4. The lower one is 1, 2, 4, 8 or 16.");
        }
    }

    /// The way that musicians write it, such as "3/4".
    @Override
    public String toString() {
        return beats + "/" + beatNote;
    }
}
