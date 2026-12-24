package jquanta.music;

import java.util.List;
import java.util.Optional;

/// Notes that sound together, such as C, E and G: the chord of C major. The name on the piano, such as C4, is not a part of
/// it, because you can play the same chord low or high.
///
/// @param root    the note that it is named after
/// @param quality the distances to the other notes
public record Chord(PitchClass root, ChordQuality quality) {

    /// Checks that the notes can be written.
    ///
    /// @throws IllegalArgumentException if a note needs more than two sharps or flats
    public Chord {
        if (root == null || quality == null) {
            throw new IllegalArgumentException("A chord needs a root and a quality, such as A and MINOR.");
        }
        quality.intervals().forEach(root::plus);
    }

    /// The major chord on this note, such as C, E and G on a C.
    public static Chord major(PitchClass root) {
        return new Chord(root, ChordQuality.MAJOR);
    }

    /// The minor chord on this note, such as A, C and E on an A.
    public static Chord minor(PitchClass root) {
        return new Chord(root, ChordQuality.MINOR);
    }

    /// The chord with these notes, or nothing if they are no chord that we know. The first note is the root.
    public static Optional<Chord> of(List<PitchClass> notes) {
        if (notes.isEmpty()) {
            return Optional.empty();
        }
        for (ChordQuality quality : ChordQuality.values()) {
            List<PitchClass> chord = quality.intervals().stream().map(notes.getFirst()::plus).toList();
            if (chord.equals(notes)) {
                return Optional.of(new Chord(notes.getFirst(), quality));
            }
        }
        return Optional.empty();
    }

    /// The names of the notes, from the root up.
    public List<PitchClass> notes() {
        return quality.intervals().stream().map(root::plus).toList();
    }

    /// The notes on the piano, close together, with the root as the lowest one.
    ///
    /// @param octave the octave of the root. The C in the middle of the piano starts octave 4
    public List<Note> notes(int octave) {
        Note lowest = root.inOctave(octave);
        return quality.intervals().stream().map(lowest::plus).toList();
    }

    /// Does this note sound in the chord? Its name doesn't matter: a D♭ is in the chord of A, which has a C♯.
    public boolean hasSoundOf(PitchClass note) {
        return notes().stream().anyMatch(note::soundsLike);
    }

    /// The name that you see above the text of a song, such as "Am" or "G7".
    @Override
    public String toString() {
        return root + quality.symbol();
    }
}
