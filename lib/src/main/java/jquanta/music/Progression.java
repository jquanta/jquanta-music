package jquanta.music;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/// Chords after each other, in a key. This is the harmony of a song.
///
/// Musicians write the chords with Roman numerals: the place of the chord in the scale. Then the same numerals work in every
/// key. I V vi IV is C G Am F in C major, and D A Bm G in D major.
///
/// @param key    the scale that the chords come from
/// @param chords the chords, in the order in which they sound
public record Progression(Scale key, List<Chord> chords) {

    private static final List<String> NUMERALS = List.of("I", "II", "III", "IV", "V", "VI", "VII");

    /// Checks that every chord is one of the key.
    ///
    /// @throws IllegalArgumentException if there are no chords, or one is not in the key
    public Progression {
        if (chords.isEmpty()) {
            throw new IllegalArgumentException("A progression needs one chord or more.");
        }
        chords = List.copyOf(chords);
        for (Chord chord : chords) {
            if (key.degreeOf(chord).isEmpty()) {
                throw new IllegalArgumentException("The chord " + chord + " is not one of " + key + ", which has "
                        + key.chords().stream().map(Chord::toString).collect(Collectors.joining(", ")) + ".");
            }
        }
    }

    /// The progression with these Roman numerals, such as "I V vi IV". Capitals are for chords with a major third, and small
    /// letters for chords with a minor third. A 7 behind the numeral gives a chord of four notes, as in "ii7 V7 I".
    ///
    /// @param key      the scale that the chords come from
    /// @param numerals the numerals, with spaces or dashes between them
    /// @throws IllegalArgumentException if there is no such chord in this key, such as "II" in C major, where the second chord
    ///                                  is minor
    public static Progression of(Scale key, String numerals) {
        return new Progression(key, Stream.of(numerals.trim().split("[\\s–-]+")).map(numeral -> chord(key, numeral)).toList());
    }

    private static Chord chord(Scale key, String text) {
        for (int degree = 1; degree <= Scale.SIZE; degree++) {
            for (Chord chord : List.of(key.chord(degree), key.seventhChord(degree))) {
                String right = numeral(key, chord);
                // The small signs are hard to type, so "vii" is fine for vii°
                if (text.equals(right) || text.equals(right.replaceAll("[°ø+]", ""))) {
                    return chord;
                }
            }
        }
        for (int degree = 1; degree <= Scale.SIZE; degree++) {
            String right = numeral(key, key.chord(degree));
            if (text.replaceAll("[°ø+7]", "").equalsIgnoreCase(right.replaceAll("[°ø+]", ""))) {
                throw new IllegalArgumentException("Chord number " + degree + " of " + key + " is " + key.chord(degree)
                        + ", so write " + right + " and not " + text + ".");
            }
        }
        throw new IllegalArgumentException("Write the chords as Roman numerals from I to VII, not as " + text + ".");
    }

    private static String numeral(Scale key, Chord chord) {
        String numeral = NUMERALS.get(key.degreeOf(chord).orElseThrow() - 1);
        ChordQuality quality = chord.quality();
        String sign = switch (quality) {
            case DIMINISHED, DIMINISHED_SEVENTH -> "°";
            case HALF_DIMINISHED_SEVENTH -> "ø";
            case AUGMENTED, AUGMENTED_MAJOR_SEVENTH -> "+";
            default -> "";
        };
        return (quality.isMinorLike() ? numeral.toLowerCase(Locale.ROOT) : numeral) + sign
                + (quality.intervals().size() == 4 ? "7" : "");
    }

    /// The Roman numeral of every chord, such as "I", "V", "vi" and "IV". A ° stands for a diminished chord, ø for a half
    /// diminished one, and + for an augmented one.
    public List<String> numerals() {
        return chords.stream().map(chord -> numeral(key, chord)).toList();
    }

    /// The same numerals in another key. Musicians call this transposing: a singer who can't reach the high notes asks for it.
    ///
    /// @throws IllegalArgumentException if the other scale is of another kind, because then its chords are others
    public Progression in(Scale otherKey) {
        if (otherKey.kind() != key.kind()) {
            throw new IllegalArgumentException("You can move " + key + " to another " + key.kind() + " scale, but not to "
                    + otherKey + ".");
        }
        return new Progression(otherKey, chords.stream()
                .map(chord -> new Chord(otherKey.note(key.degreeOf(chord).orElseThrow()), chord.quality())).toList());
    }

    /// The numerals and the key, such as "I V vi IV in C major".
    @Override
    public String toString() {
        return String.join(" ", numerals()) + " in " + key;
    }
}
