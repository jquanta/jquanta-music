package jquanta.music;

import static jquanta.music.Interval.*;

import java.util.List;
import java.util.stream.Stream;

/// The kinds of chords. Each has its own distances from the lowest note, the root. In songbooks, you see them as a sign behind
/// the root, such as the "m7" in Am7.
public enum ChordQuality {

    // Three notes, or only two

    /// Three notes, such as C, E and G. Most people find that it sounds bright.
    MAJOR("", MAJOR_THIRD, PERFECT_FIFTH),
    /// Three notes, such as A, C and E. Only the middle one is a key lower than in a major chord. Most people find that it
    /// sounds dark.
    MINOR("m", MINOR_THIRD, PERFECT_FIFTH),
    /// Three notes with a small fifth, such as B, D and F.
    DIMINISHED("dim", MINOR_THIRD, DIMINISHED_FIFTH),
    /// Three notes with a large fifth, such as C, E and G♯.
    AUGMENTED("aug", MAJOR_THIRD, AUGMENTED_FIFTH),
    /// Three notes, such as C, D and G. There is no third, so it is not major and not minor.
    SUSPENDED_SECOND("sus2", MAJOR_SECOND, PERFECT_FIFTH),
    /// Three notes, such as E, A and B. The A often goes down to G♯, and then you have the chord of E.
    SUSPENDED_FOURTH("sus4", PERFECT_FOURTH, PERFECT_FIFTH),
    /// Only two notes, such as C and G. Rock guitarists use it a lot. It is not major and not minor.
    POWER("5", PERFECT_FIFTH),

    // A sixth or a ninth, without a seventh

    /// Four notes, such as C, E, G and A.
    MAJOR_SIXTH("6", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SIXTH),
    /// Four notes, such as A, C, E and F♯. The third is minor, but the sixth is a major one.
    MINOR_SIXTH("m6", MINOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SIXTH),
    /// Five notes, such as C, E, G, A and D.
    SIXTH_NINTH("6/9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SIXTH, Interval.MAJOR_NINTH),
    /// Four notes, such as C, E, G and D.
    ADDED_NINTH("add9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_NINTH),
    /// Four notes, such as A, C, E and B.
    MINOR_ADDED_NINTH("m(add9)", MINOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_NINTH),

    // A seventh

    /// Four notes, such as G, B, D and F. This chord wants to go to another one: from G7 to C.
    DOMINANT_SEVENTH("7", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH),
    /// Four notes, such as C, E, G and B.
    MAJOR_SEVENTH("maj7", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH),
    /// Four notes, such as D, F, A and C.
    MINOR_SEVENTH("m7", MINOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH),
    /// Four notes, such as B, D, F and A.
    HALF_DIMINISHED_SEVENTH("m7♭5", MINOR_THIRD, DIMINISHED_FIFTH, Interval.MINOR_SEVENTH),
    /// Four notes, such as B, D, F and A♭.
    DIMINISHED_SEVENTH("dim7", MINOR_THIRD, DIMINISHED_FIFTH, Interval.DIMINISHED_SEVENTH),
    /// Four notes, such as A, C, E and G♯.
    MINOR_MAJOR_SEVENTH("m(maj7)", MINOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH),
    /// Four notes, such as C, E, G♯ and B.
    AUGMENTED_MAJOR_SEVENTH("maj7♯5", MAJOR_THIRD, AUGMENTED_FIFTH, Interval.MAJOR_SEVENTH),
    /// Four notes, such as C, E, G♯ and B♭.
    AUGMENTED_SEVENTH("7♯5", MAJOR_THIRD, AUGMENTED_FIFTH, Interval.MINOR_SEVENTH),
    /// Four notes, such as C, E, G♭ and B♭.
    DOMINANT_SEVENTH_FLAT_FIFTH("7♭5", MAJOR_THIRD, DIMINISHED_FIFTH, Interval.MINOR_SEVENTH),
    /// Four notes, such as G, C, D and F.
    DOMINANT_SEVENTH_SUSPENDED_FOURTH("7sus4", PERFECT_FOURTH, PERFECT_FIFTH, Interval.MINOR_SEVENTH),

    // A seventh, and more thirds on top of it

    /// Five notes, such as G, B, D, F and A.
    DOMINANT_NINTH("9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH),
    /// Five notes, such as C, E, G, B and D.
    MAJOR_NINTH("maj9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH, Interval.MAJOR_NINTH),
    /// Five notes, such as D, F, A, C and E.
    MINOR_NINTH("m9", MINOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH),
    /// Five notes, such as E, G♯, B, D and F.
    DOMINANT_SEVENTH_FLAT_NINTH("7♭9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MINOR_NINTH),
    /// Five notes, such as E, G♯, B, D and F♯♯.
    DOMINANT_SEVENTH_SHARP_NINTH("7♯9", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, AUGMENTED_NINTH),
    /// Six notes, such as G, B, D, F, A and C. Musicians often leave out the B.
    DOMINANT_ELEVENTH("11", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH, PERFECT_ELEVENTH),
    /// Six notes, such as C, E, G, B, D and F. Musicians often leave out the E.
    MAJOR_ELEVENTH("maj11", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH, Interval.MAJOR_NINTH, PERFECT_ELEVENTH),
    /// Six notes, such as D, F, A, C, E and G.
    MINOR_ELEVENTH("m11", MINOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH, PERFECT_ELEVENTH),
    /// Five notes, such as C, E, G, B and F♯.
    MAJOR_SEVENTH_SHARP_ELEVENTH("maj7♯11", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH, AUGMENTED_ELEVENTH),
    /// Seven notes, such as G, B, D, F, A, C and E. Musicians often leave out the C.
    DOMINANT_THIRTEENTH("13", MAJOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH, PERFECT_ELEVENTH,
            Interval.MAJOR_THIRTEENTH),
    /// Seven notes, such as C, E, G, B, D, F and A. Musicians often leave out the F.
    MAJOR_THIRTEENTH("maj13", MAJOR_THIRD, PERFECT_FIFTH, Interval.MAJOR_SEVENTH, Interval.MAJOR_NINTH,
            PERFECT_ELEVENTH, Interval.MAJOR_THIRTEENTH),
    /// Seven notes, such as D, F, A, C, E, G and B.
    MINOR_THIRTEENTH("m13", MINOR_THIRD, PERFECT_FIFTH, Interval.MINOR_SEVENTH, Interval.MAJOR_NINTH, PERFECT_ELEVENTH,
            Interval.MAJOR_THIRTEENTH);

    private final String symbol;
    private final List<Interval> intervals;

    ChordQuality(String symbol, Interval... others) {
        this.symbol = symbol;
        this.intervals = Stream.concat(Stream.of(UNISON), Stream.of(others)).toList();
    }

    /// What comes behind the name of the root, such as "m" in Am. For a major chord, that is nothing.
    public String symbol() {
        return symbol;
    }

    /// The distances from the root to every note, so the first one is a unison.
    public List<Interval> intervals() {
        return intervals;
    }

    /// Does it have a minor third, such as Am? Then its Roman numeral has small letters.
    boolean isMinorLike() {
        return intervals.contains(MINOR_THIRD);
    }
}
