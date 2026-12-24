package jquanta.music;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/// Seven notes that belong together, such as those of C major: C, D, E, F, G, A and B. Most songs use mainly the notes of one
/// scale. Musicians say then that the song is in that key.
///
/// Every letter comes exactly once. So G major has an F♯, and never a G♭.
///
/// @param tonic the first note, which feels like home
/// @param kind  the distances to the other notes
public record Scale(PitchClass tonic, ScaleKind kind) {

    /// How many notes a scale has.
    public static final int SIZE = 7;

    /// Checks that the notes can be written.
    ///
    /// @throws IllegalArgumentException if a note needs more than two sharps or flats
    public Scale {
        if (tonic == null || kind == null) {
            throw new IllegalArgumentException("A scale needs its first note and its kind, such as C and MAJOR.");
        }
        kind.intervals().forEach(tonic::plus);
    }

    /// The major scale that starts at this note.
    public static Scale major(PitchClass tonic) {
        return new Scale(tonic, ScaleKind.MAJOR);
    }

    /// The minor scale that starts at this note: the natural one.
    public static Scale minor(PitchClass tonic) {
        return new Scale(tonic, ScaleKind.NATURAL_MINOR);
    }

    /// All seven notes, from the first one up.
    public List<PitchClass> notes() {
        return kind.intervals().stream().map(tonic::plus).toList();
    }

    /// One note of the scale. Number 1 is the first note.
    ///
    /// @param degree from 1 to 7
    /// @throws IllegalArgumentException if there is no such note
    public PitchClass note(int degree) {
        checkDegree(degree);
        return tonic.plus(kind.intervals().get(degree - 1));
    }

    /// Is this note in the scale, with this name?
    public boolean contains(PitchClass note) {
        return notes().contains(note);
    }

    /// Are all notes of this chord in the scale?
    public boolean contains(Chord chord) {
        return notes().containsAll(chord.notes());
    }

    /// The chord of three notes that starts at this note of the scale. It takes a note, skips one, takes one, skips one and
    /// takes one.
    ///
    /// @param degree the note where it starts, from 1 to 7
    /// @throws IllegalArgumentException if there is no such note
    public Chord chord(int degree) {
        return stack(degree, 3);
    }

    /// The chord of four notes that starts at this note of the scale, such as G7 at the fifth note of C major.
    ///
    /// @param degree the note where it starts, from 1 to 7
    /// @throws IllegalArgumentException if there is no such note
    public Chord seventhChord(int degree) {
        return stack(degree, 4);
    }

    /// The seven chords of three notes.
    public List<Chord> chords() {
        return IntStream.rangeClosed(1, SIZE).mapToObj(this::chord).toList();
    }

    /// The number of this chord in the scale, such as 5 for G or G7 in C major. It is empty if the chord is not one of
    /// [#chord] or [#seventhChord].
    public Optional<Integer> degreeOf(Chord chord) {
        for (int degree = 1; degree <= SIZE; degree++) {
            if (chord.equals(chord(degree)) || chord.equals(seventhChord(degree))) {
                return Optional.of(degree);
            }
        }
        return Optional.empty();
    }

    /// Every second note of the scale, from this one up.
    private Chord stack(int degree, int size) {
        checkDegree(degree);
        List<PitchClass> notes = IntStream.range(0, size)
                .mapToObj(i -> note((degree - 1 + 2 * i) % SIZE + 1)).toList();
        return Chord.of(notes).orElseThrow();
    }

    private static void checkDegree(int degree) {
        if (degree < 1 || degree > SIZE) {
            throw new IllegalArgumentException("A scale has the notes 1 to " + SIZE + ", not " + degree + ".");
        }
    }

    /// The name, such as "C major".
    @Override
    public String toString() {
        return tonic + " " + kind;
    }
}
