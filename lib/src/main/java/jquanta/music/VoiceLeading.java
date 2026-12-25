package jquanta.music;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/// How every voice moves from one chord to the next. Think of a choir: each singer has one note of the first chord, and goes
/// to one note of the second. It sounds smooth if everybody moves only a little.
///
/// @param from the notes of the first chord, one for each voice
/// @param to   the notes of the second chord, for the same voices in the same order
public record VoiceLeading(List<Note> from, List<Note> to) {

    /// Checks that every voice has a note in both chords.
    ///
    /// @throws IllegalArgumentException if there are no voices, or one chord has more notes than the other
    public VoiceLeading {
        if (from.isEmpty() || from.size() != to.size()) {
            throw new IllegalArgumentException("Every voice needs a note in both chords, but there are " + from.size() + " and "
                    + to.size() + " notes.");
        }
        from = List.copyOf(from);
        to = List.copyOf(to);
    }

    /// The way to the next chord in which the voices move as little as possible, all together. Every note of the chord sounds,
    /// and no voice goes above the one that was above it.
    ///
    /// @param from  the notes that sound now, from low to high
    /// @param chord the next chord
    /// @throws IllegalArgumentException if the chord has more notes than there are voices, or the notes are not from low to
    ///                                  high
    public static VoiceLeading smoothest(List<Note> from, Chord chord) {
        if (from.size() < chord.notes().size()) {
            throw new IllegalArgumentException("The chord " + chord + " has " + chord.notes().size() + " notes, but there are only "
                    + from.size() + " voices.");
        }
        return smoothest(from, chord.notes());
    }

    /// The same for notes that you choose. For example, you can leave out a note of a chord that has more notes than there are
    /// voices.
    ///
    /// @param from  the notes that sound now, from low to high
    /// @param names the notes that have to sound next, in any order
    /// @throws IllegalArgumentException if there are no names or more names than voices, or the first notes are not from low
    ///                                  to high
    public static VoiceLeading smoothest(List<Note> from, List<PitchClass> names) {
        return smoothest(from, names, Direction.ANY);
    }

    /// The same, but all voices go in one direction, or keep their note. If you choose [Direction#DOWN] for chord after chord,
    /// you hear the music go down.
    ///
    /// @param from      the notes that sound now, from low to high
    /// @param names     the notes that have to sound next, in any order
    /// @param direction which way the voices may go
    /// @throws IllegalArgumentException if there are no names or more names than voices, the first notes are not from low to
    ///                                  high, or there is no way in this direction
    public static VoiceLeading smoothest(List<Note> from, List<PitchClass> names, Direction direction) {
        if (names.isEmpty() || from.size() < names.size()) {
            throw new IllegalArgumentException("Give 1 to " + from.size() + " names, one for each voice at most, not " + names + ".");
        }
        if (!from.stream().sorted().toList().equals(from)) {
            throw new IllegalArgumentException("Give the notes from low to high, not as " + from + ".");
        }
        List<VoiceLeading> all = new ArrayList<>();
        search(from, names.stream().distinct().toList(), direction, new ArrayList<>(), all);
        return all.stream().min(Comparator.comparingInt(VoiceLeading::movement).thenComparingInt(VoiceLeading::largestLeap))
                .orElseThrow(() -> new IllegalArgumentException("There is no smooth way from " + from + " to " + names + "."));
    }

    /// Tries every name for the next voice, and then the same for the voices after it.
    private static void search(List<Note> from, List<PitchClass> names, Direction direction, List<Note> chosen,
            List<VoiceLeading> all) {
        int voice = chosen.size();
        if (voice == from.size()) {
            if (chosen.stream().map(Note::pitchClass).distinct().count() == names.size()) {
                all.add(new VoiceLeading(from, chosen));
            }
            return;
        }
        Note now = from.get(voice);
        for (PitchClass name : names) {
            for (int octave = now.octave() - 1; octave <= now.octave() + 1; octave++) {
                Note next = name.inOctave(octave);
                boolean higherThanTheLast = chosen.isEmpty() || next.midi() > chosen.getLast().midi();
                Interval move = next.minus(now);
                if (higherThanTheLast && move.size() <= direction.farthest() && direction.allows(move.semitones())) {
                    chosen.add(next);
                    search(from, names, direction, chosen, all);
                    chosen.removeLast();
                }
            }
        }
    }

    /// How far every voice moves. It is less than 0 for a voice that goes down.
    public List<Interval> moves() {
        return IntStream.range(0, from.size()).mapToObj(voice -> to.get(voice).minus(from.get(voice))).toList();
    }

    /// How many semitones all voices move together, up or down. The lower, the smoother.
    public int movement() {
        return moves().stream().mapToInt(Interval::size).sum();
    }

    /// The largest number of semitones that one voice moves.
    public int largestLeap() {
        return moves().stream().mapToInt(Interval::size).max().orElseThrow();
    }

    /// How many voices keep their note.
    public int voicesThatStay() {
        return (int) moves().stream().filter(move -> move.semitones() == 0).count();
    }

    /// Do two voices move in the same direction, and are they a perfect fifth or an octave apart, before and after? Then they
    /// sound like one voice. Composers such as Bach avoided this in music for several voices.
    public boolean hasParallelFifthsOrOctaves() {
        for (int low = 0; low < from.size(); low++) {
            for (int high = low + 1; high < from.size(); high++) {
                int before = from.get(high).minus(from.get(low)).size() % Interval.OCTAVE.semitones();
                int after = to.get(high).minus(to.get(low)).size() % Interval.OCTAVE.semitones();
                boolean move = Integer.signum(moves().get(low).semitones()) * Integer.signum(moves().get(high).semitones()) > 0;
                if (move && before == after && (before == 0 || before == Interval.PERFECT_FIFTH.semitones())) {
                    return true;
                }
            }
        }
        return false;
    }
}
