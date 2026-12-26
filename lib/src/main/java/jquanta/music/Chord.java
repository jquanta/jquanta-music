package jquanta.music;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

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

    /// The chord with this name, just as you see it above the text of a song: `Chord.named("Am")`. A sharp is ♯ or #, and a flat
    /// is ♭ or b.
    ///
    /// @throws IllegalArgumentException if there is no such chord
    public static Chord named(String name) {
        String plain = plain(name.strip());
        if (!plain.isEmpty() && plain.charAt(0) >= 'A' && plain.charAt(0) <= 'G') {
            boolean sharp = plain.startsWith("#", 1);
            boolean flat = plain.startsWith("b", 1);
            PitchClass root = new PitchClass(Letter.valueOf(plain.substring(0, 1)),
                    sharp ? Accidental.SHARP : flat ? Accidental.FLAT : Accidental.NATURAL);
            String symbol = plain.substring(sharp || flat ? 2 : 1);
            for (ChordQuality quality : ChordQuality.values()) {
                if (plain(quality.symbol()).equals(symbol)) {
                    return new Chord(root, quality);
                }
            }
        }
        throw new IllegalArgumentException("There is no chord with the name \"" + name + "\". Try one such as C, Am, G7 or B♭.");
    }

    private static String plain(String name) {
        return name.replace('♯', '#').replace('♭', 'b');
    }

    /// The chord with these notes, or nothing if they are no chord that we know. The first note is the root.
    public static Optional<Chord> of(List<PitchClass> notes) {
        if (notes.isEmpty()) {
            return Optional.empty();
        }
        for (ChordQuality quality : ChordQuality.values()) {
            if (fits(quality, notes)) {
                return Optional.of(new Chord(notes.getFirst(), quality));
            }
        }
        return Optional.empty();
    }

    /// Are these the notes of this kind of chord? It only looks at the distances. If you make the chord first, that goes wrong on a
    /// B♯: some kinds of chords would need a note with three sharps there.
    private static boolean fits(ChordQuality quality, List<PitchClass> notes) {
        List<Interval> intervals = quality.intervals();
        PitchClass root = notes.getFirst();
        return intervals.size() == notes.size() && IntStream.range(0, notes.size()).allMatch(i -> {
            PitchClass note = notes.get(i);
            int semitones = note.semitonesAboveC() - root.semitonesAboveC();
            return note.letter() == root.letter().plus(intervals.get(i).steps())
                    && Math.floorMod(semitones - intervals.get(i).semitones(), Interval.OCTAVE.semitones()) == 0;
        });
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

    /// Notes of the chord on the piano, from the one that you choose up. After the last name, the names start again. From A4, four
    /// notes of the chord of A minor are A4, C5, E5 and A5.
    ///
    /// @param first the lowest note. It doesn't have to be the root
    /// @param count how many notes
    /// @throws IllegalArgumentException if the first note is not in the chord, or the count is less than 1
    public List<Note> notesFrom(Note first, int count) {
        List<PitchClass> names = notes();
        if (!hasSoundOf(first.pitchClass())) {
            throw new IllegalArgumentException("The note " + first + " is not in the chord " + this + ", which has " + names + ".");
        }
        if (count < 1) {
            throw new IllegalArgumentException("Choose 1 note or more, not " + count + ".");
        }
        return IntStream.rangeClosed(first.octave() - 1, first.octave() + count + 1).boxed()
                .flatMap(octave -> names.stream().map(name -> name.inOctave(octave)))
                .filter(note -> note.midi() >= first.midi()).sorted().limit(count).toList();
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
