package jquanta.music.pieces;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jquanta.music.Accidental;
import jquanta.music.Letter;
import jquanta.music.Note;
import jquanta.music.PitchClass;

/// One voice, while [AbcReader] is reading it. It counts in ticks: whole numbers, so that three notes of a triplet are exactly
/// as long as two normal ones.
final class AbcVoice {

    /// Many lengths divide it: 1/128 of a note, and thirds and fifths of short notes too.
    static final int TICKS_PER_WHOLE_NOTE = 5760;
    private static final int TRIPLET = 3;

    /// Notes with whole ticks. [TimedNotes] has beats.
    private record Sound(int start, int length, List<Note> notes, boolean held) { }

    /// The same for [LoudnessChange].
    private record Change(int start, int length, String to) { }

    /// From soft to loud.
    private static final List<String> LOUDNESS = List.of("pp", "p", "mp", "mf", "f", "ff");
    private static final String AT_THE_START = "mf";

    String name;
    /// "" if the file names none.
    String clef = "";
    /// The next note has a fermata.
    boolean held;
    /// How loud it is from the next note on, or null if that stays the same.
    private String nextLoudness;
    /// The next note is the first one, or the one after, of notes that get louder or softer: "<" or ">". Otherwise, it is null.
    private String startsAtNext;
    private String endsAtNext;
    /// The music gets louder ("<") or softer (">") now, since a tick. Otherwise, it is null.
    private String changes;
    private int changesSince;
    private final List<Change> loudness = new ArrayList<>();
    int position;
    int upbeat;
    int bars;

    private final List<Sound> sounds = new ArrayList<>();
    private int barStart;
    /// The signs in this bar. They count until the next bar line.
    private final Map<Note, Accidental> signs = new HashMap<>();
    private boolean tied;
    private int leftInTriplet;
    /// Only the last bar may be too short, and only if there is an upbeat.
    private boolean shortBar;

    AbcVoice(String name) {
        this.name = name;
    }

    /// The sign of a note: the one before it, or else an earlier one in this bar, or else the one of the key.
    Accidental accidental(Letter letter, int octave, Accidental written, Accidental inKey) {
        Note whiteKey = new PitchClass(letter, Accidental.NATURAL).inOctave(octave);
        if (written != null) {
            signs.put(whiteKey, written);
            return written;
        }
        Accidental earlier = signs.get(whiteKey);
        if (earlier != null) {
            return earlier;
        }
        // The standard says that a sign counts for all octaves. In printed music, it counts only for its own octave. So here
        // you have to say which one you mean
        for (Map.Entry<Note, Accidental> other : signs.entrySet()) {
            if (other.getKey().pitchClass().letter() == letter && other.getValue() != inKey) {
                throw new IllegalArgumentException("an " + letter + " in another octave has a sign in this bar. So write a sign"
                        + " before this " + letter + " too: ^ for a sharp, _ for a flat or = for none.");
            }
        }
        return inKey;
    }

    void startTriplet() {
        if (leftInTriplet > 0) {
            throw new IllegalArgumentException("a triplet starts before the last one is over.");
        }
        leftInTriplet = TRIPLET;
    }

    static boolean isLoudness(String sign) {
        return LOUDNESS.contains(sign);
    }

    /// From the next note on, it is this loud, such as "pp".
    void loudness(String sign) {
        if (nextLoudness != null) {
            throw new IllegalArgumentException("a note can't be " + nextLoudness + " and " + sign + ".");
        }
        nextLoudness = sign;
    }

    /// From the next note on, the music gets louder ("<") or softer (">").
    void startToChange(String direction) {
        startsAtNext = direction;
    }

    /// At the next note, that is over.
    void endToChange(String direction) {
        endsAtNext = direction;
    }

    private void changeLoudness() {
        if (endsAtNext != null) {
            if (!endsAtNext.equals(changes)) {
                throw new IllegalArgumentException("there is no !" + endsAtNext + "(! before this !" + endsAtNext + ")!.");
            }
            if (nextLoudness == null) {
                throw new IllegalArgumentException("how loud is it after !" + changes + ")!? Write that behind it, such as !"
                        + changes + ")!!" + (changes.equals("<") ? "f" : "p") + "!.");
            }
            String before = loudness.isEmpty() ? AT_THE_START : loudness.getLast().to;
            int steps = LOUDNESS.indexOf(nextLoudness) - LOUDNESS.indexOf(before);
            if (changes.equals("<") ? steps <= 0 : steps >= 0) {
                throw new IllegalArgumentException("the music can't get " + (changes.equals("<") ? "louder" : "softer") + " from "
                        + before + " to " + nextLoudness + ".");
            }
            loudness.add(new Change(changesSince, position - changesSince, nextLoudness));
            changes = null;
        } else if (nextLoudness != null) {
            if (changes != null) {
                throw new IllegalArgumentException("the music gets " + (changes.equals("<") ? "louder" : "softer")
                        + " here. If that is over, write !" + changes + ")!!" + nextLoudness + "!.");
            }
            loudness.add(new Change(position, 0, nextLoudness));
        }
        if (startsAtNext != null) {
            if (changes != null) {
                throw new IllegalArgumentException("the music gets louder or softer already, so !" + startsAtNext
                        + "(! can't start here.");
            }
            changes = startsAtNext;
            changesSince = position;
        }
        nextLoudness = null;
        startsAtNext = null;
        endsAtNext = null;
    }

    /// Adds notes that sound together, or a rest if there are none.
    void add(List<Note> notes, int length, boolean tieBehind) {
        if (shortBar) {
            throw new IllegalArgumentException("there is a bar before this one that is too short: bar " + bars + ".");
        }
        int ticks = length;
        if (leftInTriplet > 0) {
            if (length * 2 % TRIPLET != 0) {
                throw new IllegalArgumentException("these notes are too short for a triplet.");
            }
            ticks = length * 2 / TRIPLET;
            leftInTriplet--;
        }
        if (tieBehind && notes.isEmpty()) {
            throw new IllegalArgumentException("a rest can't have a tie.");
        }
        changeLoudness();
        if (tied) {
            Sound first = sounds.removeLast();
            if (!first.notes.equals(notes)) {
                throw new IllegalArgumentException("a tie joins equal notes, but this goes from " + first.notes + " to " + notes
                        + ". After a bar line, write the sharp or flat again.");
            }
            sounds.add(new Sound(first.start, first.length + ticks, notes, first.held || held));
        } else {
            sounds.add(new Sound(position, ticks, notes, held));
        }
        position += ticks;
        tied = tieBehind;
        held = false;
    }

    void restBars(int number, Meter meter) {
        if (position != barStart || leftInTriplet > 0) {
            throw new IllegalArgumentException("Z is a rest of a whole bar, so it stands alone in its bar.");
        }
        for (int i = 0; i < number; i++) {
            if (i > 0) {
                endBar(meter);
            }
            add(List.of(), barLength(meter), false);
        }
    }

    /// A bar line: were there enough beats?
    void endBar(Meter meter) {
        if (leftInTriplet > 0) {
            throw new IllegalArgumentException("a triplet has three notes, but here is a bar line after "
                    + (TRIPLET - leftInTriplet) + ".");
        }
        if (held) {
            throw new IllegalArgumentException("there is no note behind !fermata!.");
        }
        if (nextLoudness != null || startsAtNext != null || endsAtNext != null) {
            throw new IllegalArgumentException("there is no note behind the last sign for loud or soft.");
        }
        int length = position - barStart;
        if (length == 0 && sounds.isEmpty()) {
            // Some people start with a bar line
            return;
        }
        boolean first = barStart == 0;
        if (length == 0 || length > barLength(meter) || length < barLength(meter) && !first && upbeat == 0) {
            throw wrongBar(length, meter, bars + 1);
        }
        if (length < barLength(meter) && first) {
            upbeat = length;
        } else {
            bars++;
            shortBar = length < barLength(meter);
        }
        barStart = position;
        signs.clear();
    }

    /// The end of the piece.
    void end(Meter meter) {
        if (position > barStart || leftInTriplet > 0 || held || nextLoudness != null || startsAtNext != null || endsAtNext != null) {
            endBar(meter);
        }
        if (tied) {
            throw new IllegalArgumentException("the last note of voice " + name + " has a tie, but nothing comes after it.");
        }
        if (changes != null) {
            throw new IllegalArgumentException("in voice " + name + ", there is no !" + changes + ")! after the last !" + changes
                    + "(!.");
        }
        if (bars == 0 && upbeat > 0) {
            throw wrongBar(upbeat, meter, 1);
        }
        if (bars == 0) {
            throw new IllegalArgumentException("voice " + name + " has no whole bar.");
        }
        if (!shortBar && upbeat * 2 > barLength(meter)) {
            // A long upbeat is rare, and the last bar has the rest of it. So this must be a mistake in the first bar
            throw wrongBar(upbeat, meter, 1);
        }
        int last = position - (upbeat + (bars - 1) * barLength(meter));
        if (shortBar && last + upbeat != barLength(meter)) {
            throw new IllegalArgumentException("in voice " + name + ", the last bar and the upbeat are together "
                    + beats(last + upbeat, meter) + " beats, and not one bar.");
        }
    }

    Voice toVoice(Meter meter) {
        double ticksPerBeat = ticksPerBeat(meter);
        return new Voice(name, sounds.stream()
                .map(s -> new TimedNotes(s.start / ticksPerBeat, s.length / ticksPerBeat, s.notes, s.held)).toList(), clef, loudness.stream()
                .map(c -> new LoudnessChange(c.start / ticksPerBeat, c.length / ticksPerBeat, c.to)).toList());
    }

    /// How many beats that is, without zeros at the end.
    String beats(int ticks, Meter meter) {
        double beats = Math.round(ticks * 1000.0 / ticksPerBeat(meter)) / 1000.0;
        return beats == Math.rint(beats) ? String.valueOf((long) beats) : String.valueOf(beats);
    }

    private IllegalArgumentException wrongBar(int length, Meter meter, int number) {
        return new IllegalArgumentException("bar " + number + " of voice " + name + " has " + beats(length, meter)
                + " beats, and " + meter + " needs " + meter.beats() + ".");
    }

    private static int ticksPerBeat(Meter meter) {
        return TICKS_PER_WHOLE_NOTE / meter.beatNote();
    }

    private static int barLength(Meter meter) {
        return meter.beats() * ticksPerBeat(meter);
    }
}
