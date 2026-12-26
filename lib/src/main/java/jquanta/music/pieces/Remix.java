package jquanta.music.pieces;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import jquanta.music.Accidental;
import jquanta.music.Letter;
import jquanta.music.Note;
import jquanta.music.PitchClass;

/// Changes one thing in a piece, and leaves the rest as it is. So you can hear what that one thing does.
///
/// ```
/// Piece tune = Remix.only(Pieces.get("folk/traditional/sakura"), "Voice");
/// Piece other = Remix.otherNotes(tune, "E F A B C", "E G A B D");
/// ```
///
/// Every method gives you a new piece. The old one doesn't change.
public final class Remix {

    private static final int KEYS_IN_AN_OCTAVE = 12;

    private Remix() {
    }

    /// One voice alone, until the bar of its last note.
    ///
    /// @param voice the name of the voice, such as "Voice" or "Koto"
    /// @throws IllegalArgumentException if there is no such voice. The message has the names that you can choose from
    public static Piece only(Piece piece, String voice) {
        Voice one = piece.voice(voice);
        double end = one.notes().stream().filter(moment -> !moment.isRest()).mapToDouble(TimedNotes::end).max().orElse(0);
        double bar = piece.meter().beats();
        double last = Math.min(piece.beats(), piece.upbeat() + Math.ceil((end - piece.upbeat()) / bar - 1e-6) * bar);
        List<TimedNotes> notes = new ArrayList<>();
        for (TimedNotes moment : one.notes()) {
            if (moment.start() < last - 1e-6) {
                notes.add(moment.end() <= last ? moment
                        : new TimedNotes(moment.start(), last - moment.start(), moment.notes(), moment.held()));
            }
        }
        return copy(piece, List.of(new Voice(one.name(), notes, one.clef(), one.loudness())), piece.upbeat());
    }

    /// The same tune with other notes. The first one of the old notes becomes the first one of the new notes, and so on. The
    /// rhythm stays the same, and every note goes to the nearest key with its new name.
    ///
    /// @param from the old notes, such as "E F A B C". Notes that are not in it stay as they are
    /// @param to   just as many new notes, such as "E G A B D"
    public static Piece otherNotes(Piece piece, String from, String to) {
        List<PitchClass> old = pitchClasses(from);
        List<PitchClass> fresh = pitchClasses(to);
        if (old.size() != fresh.size()) {
            throw new IllegalArgumentException("Give every note a new one. Here are " + old.size() + " old notes and "
                    + fresh.size() + " new ones.");
        }
        return copy(piece, piece.voices().stream().map(voice -> withNotes(voice, voice.notes().stream()
                .map(moment -> new TimedNotes(moment.start(), moment.beats(), moment.notes().stream()
                        .map(note -> other(note, old, fresh)).toList(), moment.held())).toList())).toList(), piece.upbeat());
    }

    /// The same notes in the same order, but every note lasts 1 beat. So the rhythm is gone.
    ///
    /// @throws IllegalArgumentException if the piece has more than one voice, because then they don't fit together anymore
    public static Piece sameLengths(Piece piece) {
        return changed(piece, "sameLengths", moments -> {
            List<TimedNotes> even = new ArrayList<>();
            for (TimedNotes moment : moments) {
                even.add(new TimedNotes(even.size(), 1, moment.notes(), false));
            }
            while (even.size() % piece.meter().beats() != 0) {
                even.add(new TimedNotes(even.size(), 1, List.of(), false));
            }
            return even;
        });
    }

    /// The same rhythm with the same notes, but in another order. The computer mixes them, and every time, you get another one.
    ///
    /// @throws IllegalArgumentException if the piece has more than one voice, because then they don't fit together anymore
    public static Piece mixedUp(Piece piece) {
        return mixedUp(piece, new Random());
    }

    static Piece mixedUp(Piece piece, Random random) {
        return changed(piece, "mixedUp", moments -> {
            List<List<Note>> notes = new ArrayList<>(moments.stream().filter(moment -> !moment.isRest())
                    .map(TimedNotes::notes).toList());
            Collections.shuffle(notes, random);
            return moments.stream().map(moment -> moment.isRest() ? moment
                    : new TimedNotes(moment.start(), moment.beats(), notes.removeFirst(), moment.held())).toList();
        });
    }

    /// The whole piece from the last note to the first one.
    ///
    /// @throws IllegalArgumentException if the piece has more than one voice
    public static Piece backwards(Piece piece) {
        double upbeat = (piece.beats() - piece.upbeat()) % piece.meter().beats();
        Piece turned = changed(piece, "backwards", moments -> moments.reversed().stream().map(moment -> new TimedNotes(
                piece.beats() - moment.end(), moment.beats(), moment.notes(), moment.held())).toList());
        return copy(turned, turned.voices(), upbeat);
    }

    private static Piece changed(Piece piece, String method, UnaryOperator<List<TimedNotes>> change) {
        if (piece.voices().size() > 1) {
            throw new IllegalArgumentException(method + " needs a piece with one voice, and this one has "
                    + piece.voices().size() + ". Choose one first, with Remix.only(piece, \"" + piece.voices().getFirst().name()
                    + "\").");
        }
        Voice voice = piece.voices().getFirst();
        // Its signs for loud and soft belong to the old moments, so they go
        return copy(piece, List.of(new Voice(voice.name(), change.apply(voice.notes()), voice.clef())), piece.upbeat());
    }

    private static Voice withNotes(Voice voice, List<TimedNotes> notes) {
        return new Voice(voice.name(), notes, voice.clef(), voice.loudness());
    }

    private static Piece copy(Piece piece, List<Voice> voices, double upbeat) {
        return new Piece(piece.title(), piece.composer(), piece.year(), piece.genre(), piece.source(), piece.beatsPerMinute(),
                piece.meter(), piece.key(), upbeat, voices);
    }

    private static Note other(Note note, List<PitchClass> old, List<PitchClass> fresh) {
        for (int i = 0; i < old.size(); i++) {
            if (old.get(i).soundsLike(note.pitchClass())) {
                PitchClass name = fresh.get(i);
                // The nearest one: at most half an octave up or down. The name decides the number of the octave
                int up = Math.floorMod(name.semitonesAboveC() - note.midi(), KEYS_IN_AN_OCTAVE);
                int key = note.midi() + (up > KEYS_IN_AN_OCTAVE / 2 ? up - KEYS_IN_AN_OCTAVE : up);
                Note guess = name.inOctave(note.octave());
                return name.inOctave(note.octave() + Math.round((key - guess.midi()) / (float) KEYS_IN_AN_OCTAVE));
            }
        }
        return note;
    }

    /// Reads names of notes with spaces between them, such as "E F# Bb".
    static List<PitchClass> pitchClasses(String names) {
        return Stream.of(names.strip().split("\\s+")).map(Remix::pitchClass).toList();
    }

    private static PitchClass pitchClass(String name) {
        if (!name.matches("[A-G][#♯b♭]?")) {
            throw new IllegalArgumentException("There is no note \"" + name + "\". Write names such as E, F# or Bb, with spaces "
                    + "between them.");
        }
        Accidental sign = name.length() == 1 ? Accidental.NATURAL : "#♯".indexOf(name.charAt(1)) >= 0 ? Accidental.SHARP
                : Accidental.FLAT;
        return new PitchClass(Letter.valueOf(name.substring(0, 1)), sign);
    }
}
