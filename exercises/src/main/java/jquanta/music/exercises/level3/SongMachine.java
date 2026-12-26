package jquanta.music.exercises.level3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;

/** Solution of the exercise in exercises/docs/level-3/4_song_machine/song_machine.md. */
public class SongMachine {

    /** Eight folk songs. Every song has one voice, that never plays two notes together. */
    static final List<Piece> SONGS = Stream.of("au_clair_de_la_lune", "auld_lang_syne", "farmer_in_the_dell",
            "frere_jacques", "lightly_row", "loch_lomond", "twinkle", "yankee_doodle")
            .map(name -> Pieces.get("folk/traditional/" + name)).toList();
    /** Every song gets this home note: the C in the middle of the piano. */
    static final int HOME = 60;
    /** What comes after the last note. */
    static final int END = 0;

    /** One note of a song. A rest counts with the note before it. */
    record Sung(int key, double beats) {
    }

    /** What the machine knows when it chooses: the last keys, and the place in the group of 2 beats. */
    record Situation(List<Integer> lastKeys, double place) {
    }

    public static void main(String[] args) {
        Random random = new Random();
        List<List<Integer>> songs = new ArrayList<>();
        for (Piece song : SONGS) {
            songs.add(keys(song));
        }
        Map<List<Integer>, List<Integer>> one = learn(songs, 1);
        System.out.println("After " + HOME + ": " + counts(one.get(List.of(HOME))));
        for (int back = 1; back <= 8; back++) {
            Map<List<Integer>, List<Integer>> learned = learn(songs, back);
            System.out.printf("Looks back %d: can choose in %.0f%%, sings an old song in %.1f%%%n", back,
                    100 * canChoose(learned), 100 * oldSong(songs, back));
        }
        chart(songs).show();
        for (int back : new int[] {1, 2, 4}) {
            List<Integer> melody = invent(learn(songs, back), back, random);
            System.out.println("Looks back " + back + ": " + melody);
            sound(melody.stream().limit(32).map(key -> new Sung(key, 0.5)).toList()).play();
        }
        sound(goodSong(random)).play();
        sound(songWithPlan(random)).play();
    }

    /** The notes of a song, moved so that its home note is 60. */
    static List<Sung> sung(Piece song) {
        int move = -song.key().tonic().semitonesAboveC();
        List<Sung> sung = new ArrayList<>();
        for (TimedNotes moment : song.voices().getFirst().notes()) {
            if (moment.isRest()) {
                Sung last = sung.removeLast();
                sung.add(new Sung(last.key(), last.beats() + moment.beats()));
            } else {
                sung.add(new Sung(moment.notes().getFirst().midi() + move, moment.beats()));
            }
        }
        return sung;
    }

    static List<Integer> keys(Piece song) {
        return sung(song).stream().map(Sung::key).toList();
    }

    /** The last few of these keys. At the beginning, there are fewer of them. */
    static List<Integer> last(List<Integer> keys, int back) {
        return List.copyOf(keys.subList(Math.max(0, keys.size() - back), keys.size()));
    }

    /** For every few keys in a row: all keys that came next in the songs. Often the same one is in the list many times. */
    static Map<List<Integer>, List<Integer>> learn(List<List<Integer>> songs, int back) {
        Map<List<Integer>, List<Integer>> learned = new HashMap<>();
        for (List<Integer> song : songs) {
            for (int i = 0; i <= song.size(); i++) {
                int next = i < song.size() ? song.get(i) : END;
                learned.computeIfAbsent(last(song.subList(0, i), back), k -> new ArrayList<>()).add(next);
            }
        }
        return learned;
    }

    static Map<Integer, Integer> counts(List<Integer> keys) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (int key : keys) {
            counts.merge(key, 1, Integer::sum);
        }
        return counts;
    }

    static List<Integer> invent(Map<List<Integer>, List<Integer>> learned, int back, Random random) {
        List<Integer> melody = new ArrayList<>();
        while (true) {
            List<Integer> choices = learned.get(last(melody, back));
            int next = choices.get(random.nextInt(choices.size()));
            if (next == END) {
                return melody;
            }
            melody.add(next);
        }
    }

    /** In which part of all places in the songs there was more than one key that could come next. */
    static double canChoose(Map<List<Integer>, List<Integer>> learned) {
        int places = 0;
        int withChoice = 0;
        for (List<Integer> choices : learned.values()) {
            places += choices.size();
            if (new HashSet<>(choices).size() > 1) {
                withChoice += choices.size();
            }
        }
        return (double) withChoice / places;
    }

    /** The chance that the machine sings one of the songs that it learned from, from the first note to the last. */
    static double oldSong(List<List<Integer>> songs, int back) {
        Map<List<Integer>, List<Integer>> learned = learn(songs, back);
        double sum = 0;
        for (List<Integer> song : songs) {
            double chance = 1;
            for (int i = 0; i <= song.size(); i++) {
                int next = i < song.size() ? song.get(i) : END;
                List<Integer> choices = learned.get(last(song.subList(0, i), back));
                chance *= (double) counts(choices).get(next) / choices.size();
            }
            sum += chance;
        }
        return sum;
    }

    static SimpleChart chart(List<List<Integer>> songs) {
        SimpleChart chart = new SimpleChart("What the song machine does");
        chart.setXAxis("How many notes it looks back");
        chart.setYAxis("%");
        for (int back = 1; back <= 8; back++) {
            chart.addPoint("It can choose the next note", back, 100 * canChoose(learn(songs, back)));
            chart.addPoint("It sings an old song", back, 100 * oldSong(songs, back));
        }
        return chart;
    }

    /** What came next in the songs, with its length. The key is END after the last note. */
    static Map<Situation, List<Sung>> learnRhythm(int back) {
        Map<Situation, List<Sung>> learned = new HashMap<>();
        for (Piece song : SONGS) {
            List<Integer> before = new ArrayList<>();
            double beat = -song.upbeat();
            List<Sung> notes = new ArrayList<>(sung(song));
            notes.add(new Sung(END, 0));
            for (Sung note : notes) {
                Situation now = new Situation(last(before, back), place(beat));
                learned.computeIfAbsent(now, k -> new ArrayList<>()).add(note);
                before.add(note.key());
                beat += note.beats();
            }
        }
        return learned;
    }

    /** The place in the group of 2 beats, from 0 up to 2. Also for a beat before the first bar, that is less than 0. */
    static double place(double beat) {
        return ((beat % 2) + 2) % 2;
    }

    /** The beats of an upbeat come before the first bar, just like in some of the songs. */
    static List<Sung> inventWithRhythm(Map<Situation, List<Sung>> learned, int back, double upbeat, Random random) {
        double beat = -upbeat;
        List<Sung> song = new ArrayList<>();
        List<Integer> before = new ArrayList<>();
        while (true) {
            List<Sung> choices = learned.get(new Situation(last(before, back), place(beat)));
            Sung next = choices.get(random.nextInt(choices.size()));
            if (next.key() == END) {
                return song;
            }
            song.add(next);
            before.add(next.key());
            beat += next.beats();
        }
    }

    static double beats(List<Sung> song) {
        return song.stream().mapToDouble(Sung::beats).sum();
    }

    /** Invents songs until there is one of 32 beats that ends on the home note. */
    static List<Sung> goodSong(Random random) {
        Map<Situation, List<Sung>> learned = learnRhythm(2);
        while (true) {
            double upbeat = SONGS.get(random.nextInt(SONGS.size())).upbeat();
            List<Sung> song = inventWithRhythm(learned, 2, upbeat, random);
            if (isGood(song)) {
                return song;
            }
        }
    }

    static boolean isGood(List<Sung> song) {
        return beats(song) == 32 && song.getLast().key() == HOME;
    }

    /** The extra challenge: a line, the same line again, another line, and the first line once more. */
    static List<Sung> songWithPlan(Random random) {
        Map<Situation, List<Sung>> learned = learnRhythm(2);
        List<Sung> a = line(learned, random);
        List<Sung> b = line(learned, random);
        List<Sung> song = new ArrayList<>();
        for (List<Sung> line : List.of(a, a, b, a)) {
            song.addAll(line);
        }
        return song;
    }

    /** The beginning of an invented song: 8 beats, and the last note is the home note. */
    private static List<Sung> line(Map<Situation, List<Sung>> learned, Random random) {
        while (true) {
            List<Sung> song = inventWithRhythm(learned, 2, 0, random);
            for (int i = 1; i <= song.size(); i++) {
                List<Sung> line = song.subList(0, i);
                if (beats(line) == 8 && line.getLast().key() == HOME) {
                    return line;
                }
            }
        }
    }

    static SimpleSound sound(List<Sung> song) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 110);
        for (Sung note : song) {
            sound.add(note.beats(), note.key());
        }
        return sound;
    }
}
