package jquanta.music.pieces;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import jquanta.music.Note;

/// A small piece of a melody or a rhythm that you want to find again: `Motif.tune(piece, "Viola", 1, 8).placesIn(piece)`.
///
/// A tune is the same if it has the same rhythm, and goes up and down in the same way. So it can start on another note, or sound
/// in a chord together with other notes. For a rhythm, only the lengths of the notes matter.
public final class Motif {

    private static final double TINY = 1e-6;
    private static final int KEYS = 128;

    /// A place where the motif is.
    ///
    /// @param voice the name of the voice that plays it
    /// @param start when it starts, in beats from the start of the piece
    /// @param beats how long it lasts, in beats
    public record Place(String voice, double start, double beats) {

        /// Does a note that starts at this beat belong to it?
        public boolean has(double beat) {
            return beat > start - TINY && beat < start + beats - TINY;
        }
    }

    private final List<TimedNotes> moments;
    private final boolean onlyRhythm;

    private Motif(List<TimedNotes> moments, boolean onlyRhythm) {
        // A rest at the end is not a part of it
        int end = moments.size();
        while (end > 0 && moments.get(end - 1).isRest()) {
            end--;
        }
        int start = 0;
        while (start < end && moments.get(start).isRest()) {
            start++;
        }
        if (start == end) {
            throw new IllegalArgumentException("This voice is silent in these bars, so there is nothing to find.");
        }
        this.moments = List.copyOf(moments.subList(start, end));
        this.onlyRhythm = onlyRhythm;
    }

    /// The tune that a voice plays in some bars. If it plays a few notes together, the highest one is the tune.
    ///
    /// @param voice    the name of the voice, such as "Viola"
    /// @param firstBar the number of the first bar
    /// @param lastBar  the number of the last bar. It can be the same one
    /// @throws IllegalArgumentException if there is no such voice or bar, or if the voice is silent there
    public static Motif tune(Piece piece, String voice, int firstBar, int lastBar) {
        return new Motif(moments(piece, voice, firstBar, lastBar), false);
    }

    /// The rhythm that a voice plays in some bars.
    ///
    /// @param voice    the name of the voice, such as "Viola"
    /// @param firstBar the number of the first bar
    /// @param lastBar  the number of the last bar. It can be the same one
    /// @throws IllegalArgumentException if there is no such voice or bar, or if the voice is silent there
    public static Motif rhythm(Piece piece, String voice, int firstBar, int lastBar) {
        return new Motif(moments(piece, voice, firstBar, lastBar), true);
    }

    private static List<TimedNotes> moments(Piece piece, String name, int firstBar, int lastBar) {
        if (firstBar < 1 || lastBar < firstBar || lastBar > piece.bars()) {
            throw new IllegalArgumentException("Choose bars from 1 to " + piece.bars() + ", not " + firstBar + " to " + lastBar
                    + ".");
        }
        Voice voice = piece.voice(name);
        return IntStream.rangeClosed(firstBar, lastBar).boxed().flatMap(bar -> piece.bar(voice, bar).stream()).toList();
    }

    /// All places where a voice plays it, from the first voice to the last one, and from the start to the end. They never overlap.
    public List<Place> placesIn(Piece piece) {
        List<Place> places = new ArrayList<>();
        for (Voice voice : piece.voices()) {
            List<TimedNotes> notes = voice.notes();
            int i = 0;
            while (i + moments.size() <= notes.size()) {
                List<TimedNotes> found = notes.subList(i, i + moments.size());
                if (fits(found)) {
                    double start = found.getFirst().start();
                    places.add(new Place(voice.name(), start, found.getLast().end() - start));
                    i += moments.size();
                } else {
                    i++;
                }
            }
        }
        return places;
    }

    private boolean fits(List<TimedNotes> found) {
        for (int i = 0; i < moments.size(); i++) {
            TimedNotes here = found.get(i);
            TimedNotes mine = moments.get(i);
            if (here.isRest() != mine.isRest() || Math.abs(here.beats() - mine.beats()) > TINY) {
                return false;
            }
        }
        // Which key is the first note? In a chord, it can be any of them
        return onlyRhythm || found.getFirst().notes().stream().mapToInt(Note::midi).anyMatch(first -> goesTheSameWay(found, first));
    }

    private boolean goesTheSameWay(List<TimedNotes> found, int first) {
        int higher = first - top(moments.getFirst()).orElse(KEYS);
        return IntStream.range(0, moments.size()).allMatch(i -> {
            OptionalInt mine = top(moments.get(i));
            return mine.isEmpty()
                    || found.get(i).notes().stream().mapToInt(Note::midi).anyMatch(key -> key == mine.getAsInt() + higher);
        });
    }

    private static OptionalInt top(TimedNotes moment) {
        return moment.notes().stream().mapToInt(Note::midi).max();
    }
}
