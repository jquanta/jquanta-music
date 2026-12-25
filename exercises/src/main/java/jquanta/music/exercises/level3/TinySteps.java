package jquanta.music.exercises.level3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/** Solution of the exercise in exercises/docs/level-3/3_tiny_steps/tiny_steps.md. */
public class TinySteps {

    static final Piece PRELUDE = Pieces.get("classical/chopin/prelude_e_minor");
    static final Voice MELODY = PRELUDE.voices().get(0);
    static final Voice LEFT_HAND = PRELUDE.voices().get(1);
    /** The first half of the piece. After it, the melody starts again. */
    static final int BARS = 12;
    static final List<Integer> FIRST = List.of(55, 59, 64);
    static final List<Integer> LAST = List.of(47, 51, 57);

    /** What the left hand plays instead of this chord. */
    interface Change {
        List<Integer> of(List<Integer> chord);
    }

    public static void main(String[] args) {
        System.out.println("The melody in bars 1 to 4: " + beatsPerKey(MELODY, 4));
        List<List<Integer>> chords = chords();
        for (int i = 1; i < chords.size(); i++) {
            System.out.println(chords.get(i - 1) + " to " + chords.get(i) + ": " + moves(chords.get(i - 1), chords.get(i)));
        }
        chart().show();

        version(chord -> chord, 25).play();
        version(chord -> FIRST, 25).play();
        version(TinySteps::up, 25).play();
        version(chord -> chord, 100).play();

        System.out.println(routes(FIRST, 0, new HashMap<>()) + " routes");
        System.out.println(routes(FIRST, 2, new HashMap<>()) + " routes without a clash");
        List<List<Integer>> route = randomRoute(new Random(), 2);
        System.out.println(route);
        withRoute(route).play();
    }

    /** How many beats each key sounds, from bar 1. The first number is the key. */
    static Map<Integer, Double> beatsPerKey(Voice voice, int bars) {
        Map<Integer, Double> beats = new HashMap<>();
        for (int bar = 1; bar <= bars; bar++) {
            for (TimedNotes moment : PRELUDE.bar(voice, bar)) {
                for (Note note : moment.notes()) {
                    beats.merge(note.midi(), moment.beats(), Double::sum);
                }
            }
        }
        return beats;
    }

    static List<Integer> keys(TimedNotes moment) {
        return moment.notes().stream().map(Note::midi).toList();
    }

    /** All chords of the left hand in the first half. A chord that is the same as the one before doesn't count. */
    static List<List<Integer>> chords() {
        List<List<Integer>> chords = new ArrayList<>();
        for (int bar = 1; bar <= BARS; bar++) {
            for (TimedNotes moment : PRELUDE.bar(LEFT_HAND, bar)) {
                if (!moment.isRest() && (chords.isEmpty() || !chords.getLast().equals(keys(moment)))) {
                    chords.add(keys(moment));
                }
            }
        }
        return chords;
    }

    /** How many keys each voice goes up. It's less than 0 if it goes down. */
    static List<Integer> moves(List<Integer> from, List<Integer> to) {
        List<Integer> moves = new ArrayList<>();
        for (int i = 0; i < from.size(); i++) {
            moves.add(to.get(i) - from.get(i));
        }
        return moves;
    }

    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("Chopin, the first 12 bars");
        chart.setXAxis("Bar");
        chart.setYAxis("Piano key");
        String[] names = {"Left hand, low", "Left hand, middle", "Left hand, high"};
        for (int bar = 1; bar <= BARS; bar++) {
            for (TimedNotes moment : PRELUDE.bar(MELODY, bar)) {
                addLine(chart, "Melody", moment, keys(moment).getFirst());
            }
            for (TimedNotes moment : PRELUDE.bar(LEFT_HAND, bar)) {
                for (int i = 0; i < moment.notes().size(); i++) {
                    addLine(chart, names[i], moment, keys(moment).get(i));
                }
            }
        }
        return chart;
    }

    /** A flat line for as long as the note sounds. Bar 1 begins at 1, and has 2 beats. */
    private static void addLine(SimpleChart chart, String name, TimedNotes moment, int key) {
        chart.addPoint(name, 1 + (moment.start() - PRELUDE.upbeat()) / 2, key);
        chart.addPoint(name, 1 + (moment.end() - PRELUDE.upbeat()) / 2, key);
    }

    /** The first half with Chopin's melody, and with a left hand that is changed. */
    static SimpleSound version(Change change, double beatsPerMinute) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, beatsPerMinute);
        addMelody(sound);
        for (int bar = 1; bar <= BARS; bar++) {
            for (TimedNotes moment : PRELUDE.bar(LEFT_HAND, bar)) {
                if (!moment.isRest()) {
                    sound.addAt(moment.start(), moment.beats(), array(change.of(keys(moment))));
                }
            }
        }
        return sound;
    }

    static void addMelody(SimpleSound sound) {
        for (int bar = 0; bar <= BARS; bar++) {
            for (TimedNotes moment : PRELUDE.bar(MELODY, bar)) {
                sound.addAt(moment.start(), moment.beats(), Note.midi(moment.notes()));
            }
        }
    }

    /** Every step down becomes a step up, like in a mirror. */
    static List<Integer> up(List<Integer> chord) {
        List<Integer> mirror = new ArrayList<>();
        for (int i = 0; i < chord.size(); i++) {
            mirror.add(2 * FIRST.get(i) - chord.get(i));
        }
        return mirror;
    }

    static int[] array(List<Integer> keys) {
        return keys.stream().mapToInt(Integer::intValue).toArray();
    }

    /** The chord in which one voice is one key lower. */
    static List<Integer> lower(List<Integer> chord, int voice) {
        List<Integer> next = new ArrayList<>(chord);
        next.set(voice, chord.get(voice) - 1);
        return next;
    }

    /**
     * How many routes go from this chord to the last one, if one voice goes one key down each time.
     *
     * @param apart how many keys there must be between two voices at least. With 0, there is no rule
     * @param known the answers that we found before
     */
    static long routes(List<Integer> chord, int apart, Map<List<Integer>, Long> known) {
        if (apart > 0 && (chord.get(1) - chord.get(0) < apart || chord.get(2) - chord.get(1) < apart)) {
            return 0;
        }
        if (chord.equals(LAST)) {
            return 1;
        }
        if (known.containsKey(chord)) {
            return known.get(chord);
        }
        long routes = 0;
        for (int voice = 0; voice < 3; voice++) {
            if (chord.get(voice) > LAST.get(voice)) {
                routes += routes(lower(chord, voice), apart, known);
            }
        }
        known.put(chord, routes);
        return routes;
    }

    /** One route, and every route has the same chance. */
    static List<List<Integer>> randomRoute(Random random, int apart) {
        Map<List<Integer>, Long> known = new HashMap<>();
        List<List<Integer>> route = new ArrayList<>(List.of(FIRST));
        while (!route.getLast().equals(LAST)) {
            List<Integer> chord = route.getLast();
            long ticket = random.nextLong(routes(chord, apart, known));
            for (int voice = 0; voice < 3; voice++) {
                if (chord.get(voice) > LAST.get(voice)) {
                    long behind = routes(lower(chord, voice), apart, known);
                    if (ticket < behind) {
                        route.add(lower(chord, voice));
                        break;
                    }
                    ticket -= behind;
                }
            }
        }
        return route;
    }

    /** Chopin's melody with this route below it: every chord takes 1 beat, so 4 short notes. */
    static SimpleSound withRoute(List<List<Integer>> route) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 25);
        addMelody(sound);
        for (int i = 0; i < 4 * route.size(); i++) {
            sound.addAt(PRELUDE.upbeat() + i / 4.0, 0.25, array(route.get(i / 4)));
        }
        return sound;
    }
}
