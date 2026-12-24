package jquanta.music;

import static jquanta.music.Interval.*;

import java.util.List;
import java.util.stream.Stream;

/// The kinds of scales. Each has seven notes, at its own distances from the first one.
public enum ScaleKind {

    /// Do, re, mi, fa, sol, la, ti. Most people find that it sounds happy or bright.
    MAJOR("major", MAJOR_SECOND, MAJOR_THIRD, PERFECT_FOURTH, PERFECT_FIFTH, MAJOR_SIXTH, MAJOR_SEVENTH),
    /// The white keys from A to A. Most people find that it sounds sad or dark.
    NATURAL_MINOR("minor", MAJOR_SECOND, MINOR_THIRD, PERFECT_FOURTH, PERFECT_FIFTH, MINOR_SIXTH, MINOR_SEVENTH),
    /// Minor, but its seventh note is one key higher. So its fifth chord is major, and pulls back to the first one.
    HARMONIC_MINOR("harmonic minor", MAJOR_SECOND, MINOR_THIRD, PERFECT_FOURTH, PERFECT_FIFTH, MINOR_SIXTH, MAJOR_SEVENTH);

    private final String text;
    private final List<Interval> intervals;

    ScaleKind(String text, Interval... others) {
        this.text = text;
        this.intervals = Stream.concat(Stream.of(UNISON), Stream.of(others)).toList();
    }

    /// The distances from the first note to all seven, so the first one is a unison.
    public List<Interval> intervals() {
        return intervals;
    }

    /// The name, such as "harmonic minor".
    @Override
    public String toString() {
        return text;
    }
}
