package jquanta.music;

import static jquanta.music.Interval.*;

import java.util.List;
import java.util.stream.Stream;

/// The kinds of chords. Each has its own distances from the lowest note, the root.
public enum ChordQuality {

    /// Three notes, such as C, E and G. Most people find that it sounds bright.
    MAJOR("", MAJOR_THIRD, PERFECT_FIFTH),
    /// Three notes, such as A, C and E. Only the middle one is a key lower than in a major chord. Most people find that it
    /// sounds dark.
    MINOR("m", MINOR_THIRD, PERFECT_FIFTH),
    /// Three notes with a small fifth, such as B, D and F.
    DIMINISHED("dim", MINOR_THIRD, DIMINISHED_FIFTH),
    /// Three notes with a large fifth, such as C, E and G♯.
    AUGMENTED("aug", MAJOR_THIRD, AUGMENTED_FIFTH),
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
    AUGMENTED_MAJOR_SEVENTH("maj7♯5", MAJOR_THIRD, AUGMENTED_FIFTH, Interval.MAJOR_SEVENTH);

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
