package jquanta.music.pieces;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import jquanta.music.Chord;
import jquanta.music.Interval;
import jquanta.music.Note;
import jquanta.music.Scale;

/// Makes a piece out of layers: a few chords that come back in every round, and voices that join or stop when you want.
///
/// ```
/// Layers storm = new Layers("My storm", 100);
/// storm.setChords("Am", "F", "C", "G");
/// storm.setRhythm(1, 0.5, 0.5, 1, 1);
/// storm.setLoudness("pp", "mf", "ff");
/// storm.addVoice("Cello", "xxx");
/// storm.addVoice("Viola", ".x*");
/// Piece piece = storm.piece();
/// ```
///
/// Every sign in the plan of a voice is one round:
///
/// | Sign | What the voice does |
/// |---|---|
/// | `.` | Nothing |
/// | `x` | Plays the rhythm |
/// | `-` | Plays one long note for each chord |
/// | `*` | Plays fast notes, up and down |
///
/// Add the lowest voice first. It plays the note that the chord is named after, and every next voice plays a higher note of it.
public final class Layers {

    private static final String SIGNS = ".x-*";
    private static final double FAST = 0.5;
    /// The first voice goes no higher than this, and the second one starts from here.
    private static final int LOW = 52;
    private static final int MOST_VOICES = 8;

    private record Plan(String name, String rounds) {
    }

    private final String title;
    private final double beatsPerMinute;
    private List<Chord> chords = List.of(Chord.named("C"));
    private double[] rhythm = {1, 1, 1, 1};
    private List<String> loudness = List.of();
    private final List<Plan> plans = new ArrayList<>();

    /// Starts without voices, with only the chord of C, and four notes of 1 beat for each chord.
    ///
    /// @param beatsPerMinute how fast it goes
    public Layers(String title, double beatsPerMinute) {
        this.title = title;
        this.beatsPerMinute = beatsPerMinute;
    }

    /// The chords of one round, by their names, such as "Am" or "G7". Each one lasts as long as the rhythm.
    public void setChords(String... names) {
        if (names.length == 0) {
            throw new IllegalArgumentException("Choose one chord or more, such as \"Am\".");
        }
        chords = Stream.of(names).map(Chord::named).toList();
    }

    /// How long the notes of the rhythm last, in beats. Together, they have to be a whole number of beats.
    public void setRhythm(double... beats) {
        double sum = 0;
        for (double beat : beats) {
            if (!(beat > 0)) {
                throw new IllegalArgumentException("A note lasts more than 0 beats, not " + beat + ".");
            }
            sum += beat;
        }
        if (sum == 0 || Math.abs(sum - Math.rint(sum)) > 1e-6) {
            throw new IllegalArgumentException("Your rhythm lasts " + sum + " beats. Make it a whole number, such as 4.");
        }
        rhythm = beats.clone();
    }

    /// How loud each round is: "pp" (very soft), "p", "mp", "mf", "f" or "ff" (very loud). After the last one, it stays the same.
    public void setLoudness(String... rounds) {
        for (String sign : rounds) {
            if (!List.of("pp", "p", "mp", "mf", "f", "ff").contains(sign)) {
                throw new IllegalArgumentException("There is no loudness \"" + sign + "\". Choose one of pp, p, mp, mf, f, ff.");
            }
        }
        loudness = List.of(rounds);
    }

    /// Adds a voice above the others.
    ///
    /// @param name what you call it
    /// @param plan one sign for each round: `.` is silent, `x` is the rhythm, `-` is one long note, and `*` is fast notes
    public void addVoice(String name, String plan) {
        for (char sign : plan.toCharArray()) {
            if (SIGNS.indexOf(sign) < 0) {
                throw new IllegalArgumentException("The plan of " + name + " has the sign " + sign + ". Use only . x - and *");
            }
        }
        if (plan.isEmpty() || !plans.isEmpty() && plan.length() != plans.getFirst().rounds().length()) {
            throw new IllegalArgumentException("Every voice needs as many signs as the others. " + name + " has " + plan.length()
                    + (plans.isEmpty() ? "." : ", and " + plans.getFirst().name() + " has "
                    + plans.getFirst().rounds().length() + "."));
        }
        if (plans.size() == MOST_VOICES) {
            throw new IllegalArgumentException("There is only room for " + MOST_VOICES + " voices.");
        }
        plans.add(new Plan(name, plan));
    }

    /// The whole piece. The highest voice comes first, just like in a book for an orchestra.
    public Piece piece() {
        if (plans.isEmpty()) {
            throw new IllegalArgumentException("Add a voice first, such as addVoice(\"Cello\", \"xxx\").");
        }
        double chordBeats = 0;
        for (double beats : rhythm) {
            chordBeats += beats;
        }
        chordBeats = Math.rint(chordBeats);
        double roundBeats = chordBeats * chords.size();
        List<LoudnessChange> changes = new ArrayList<>();
        for (int round = 0; round < Math.min(loudness.size(), plans.getFirst().rounds().length()); round++) {
            changes.add(new LoudnessChange(round * roundBeats, 0, loudness.get(round)));
        }
        List<Voice> voices = new ArrayList<>();
        for (int number = 0; number < plans.size(); number++) {
            List<TimedNotes> notes = new ArrayList<>();
            for (char sign : plans.get(number).rounds().toCharArray()) {
                for (Chord chord : chords) {
                    addChord(notes, sign, note(chord, number), note(chord, number + 1), chordBeats);
                }
            }
            voices.add(new Voice(plans.get(number).name(), notes, number < 2 ? "bass" : "treble", changes));
        }
        Collections.reverse(voices);
        Chord first = chords.getFirst();
        boolean minor = first.quality().intervals().contains(Interval.MINOR_THIRD);
        Scale key = minor ? Scale.minor(first.root()) : Scale.major(first.root());
        return new Piece(title, "You", java.time.Year.now().getValue(), "own", "Made with Layers", beatsPerMinute,
                new Meter(beatsInABar((int) chordBeats), 4), key, 0, voices);
    }

    private void addChord(List<TimedNotes> notes, char sign, Note note, Note above, double chordBeats) {
        double start = notes.isEmpty() ? 0 : notes.getLast().end();
        switch (sign) {
            case '.' -> notes.add(new TimedNotes(start, chordBeats, List.of(), false));
            case '-' -> notes.add(new TimedNotes(start, chordBeats, List.of(note), false));
            case 'x' -> {
                for (double beats : rhythm) {
                    notes.add(new TimedNotes(start, beats, List.of(note), false));
                    start += beats;
                }
            }
            default -> {
                for (int i = 0; i < chordBeats / FAST; i++) {
                    notes.add(new TimedNotes(start + i * FAST, FAST, List.of(i % 2 == 0 ? note : above), false));
                }
            }
        }
    }

    /// The first voice has the root. The others have the notes of the chord above it, one after another.
    private static Note note(Chord chord, int number) {
        if (number == 0) {
            Note root = chord.root().inOctave(3);
            return root.midi() > LOW ? chord.root().inOctave(2) : root;
        }
        Note lowest = chord.notesFrom(chord.root().inOctave(2), 3 * chord.notes().size()).stream()
                .filter(note -> note.midi() > LOW).findFirst().orElseThrow();
        return chord.notesFrom(lowest, number).getLast();
    }

    private static int beatsInABar(int beats) {
        return beats <= 4 ? beats : beats % 4 == 0 ? 4 : beats % 3 == 0 ? 3 : beats % 2 == 0 ? 2 : beats;
    }
}
