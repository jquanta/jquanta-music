package jquanta.music.exercises.level1;

import java.util.Random;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-1/5_twelve_bars/twelve_bars.md. */
public class TwelveBars {

    /** The lowest key of chord 1. Everything else is counted from here. */
    static final int HOME = 48;

    /** The bass of one bar: eight notes, as a number of keys above the lowest key of the chord. */
    static final int[] WALK = {0, 4, 7, 9, 10, 9, 7, 4};

    /** The plan of a blues: the chord of each of the twelve bars. */
    static final int[] PLAN = {1, 1, 1, 1, 4, 4, 1, 1, 5, 4, 1, 5};

    /** The keys for the solo: five different notes, and the first one again, an octave higher. */
    static final int[] SOLO = {72, 75, 77, 79, 82, 84};

    public static void main(String[] args) {
        // Steps 1 to 3: the band
        SimpleSound band = new SimpleSound(Instrument.PIANO, 120);
        addBand(band);
        band.play();

        // Step 4: which notes fit?
        System.out.println("Five notes: " + percentage(new int[] {0, 3, 5, 7, 10}) + "%");
        System.out.println("The major scale: " + percentage(new int[] {0, 2, 4, 5, 7, 9, 11}) + "%");
        System.out.println("All keys: " + percentage(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}) + "%");

        // Step 5: ask, ask again, and answer
        Random random = new Random();
        int[] question = phrase(random);
        int[] answer = answer(random);
        SimpleSound blues = new SimpleSound(Instrument.PIANO, 120);
        addBand(blues);
        addPhrase(blues, 0, question);
        addPhrase(blues, 4, question);
        addPhrase(blues, 8, answer);
        blues.play();

        SimpleChart chart = new SimpleChart("One round of blues");
        chart.setXAxis("Bar");
        chart.setYAxis("Key");
        addLine(chart, "Question", 0, question);
        addLine(chart, "The same question", 4, question);
        addLine(chart, "Answer", 8, answer);
        for (int bar = 0; bar < PLAN.length; bar++) {
            for (int i = 0; i < WALK.length; i++) {
                chart.addPoint("Bass", bar + 1 + i / 8.0, chord(PLAN[bar])[0] - 12 + WALK[i]);
            }
        }
        chart.show();
    }

    /** The four keys of chord 1, 4 or 5. */
    static int[] chord(int number) {
        int low = HOME;
        if (number == 4) {
            low = HOME + 5;
        } else if (number == 5) {
            low = HOME + 7;
        }
        return new int[] {low, low + 4, low + 7, low + 10};
    }

    /** One round of the plan: a chord in every bar, and a bass that walks below it. */
    static void addBand(SimpleSound sound) {
        for (int bar = 0; bar < PLAN.length; bar++) {
            int[] chord = chord(PLAN[bar]);
            sound.addAt(4 * bar, 4, chord);
            int[] bass = new int[WALK.length];
            for (int i = 0; i < WALK.length; i++) {
                bass[i] = chord[0] - 12 + WALK[i];
            }
            addLongShort(sound, bar, bass);
        }
    }

    /** Adds eight notes in one bar: long, short, long, short, and so on. */
    static void addLongShort(SimpleSound sound, int bar, int[] keys) {
        for (int beat = 0; beat < 4; beat++) {
            double start = 4 * bar + beat;
            sound.addAt(start, 2.0 / 3, keys[2 * beat]);
            sound.addAt(start + 2.0 / 3, 1.0 / 3, keys[2 * beat + 1]);
        }
    }

    /** Is this key one of the notes of the chord? It doesn't matter in which octave. */
    static boolean fits(int key, int[] chord) {
        for (int note : chord) {
            if (note % 12 == key % 12) {
                return true;
            }
        }
        return false;
    }

    /** How many of these notes fit in the chord? They are counted in keys above HOME. */
    static int howManyFit(int[] notes, int[] chord) {
        int count = 0;
        for (int note : notes) {
            if (fits(HOME + note, chord)) {
                count++;
            }
        }
        return count;
    }

    /** If you choose one of these notes by chance, in any of the twelve bars, how often does it fit? */
    static long percentage(int[] notes) {
        int count = 0;
        for (int number : PLAN) {
            count += howManyFit(notes, chord(number));
        }
        return Math.round(100.0 * count / (PLAN.length * notes.length));
    }

    /** Nine notes of the solo. Each one is the same as the one before it, or its neighbor. */
    static int[] phrase(Random random) {
        int[] keys = new int[9];
        int place = random.nextInt(SOLO.length);
        for (int i = 0; i < keys.length; i++) {
            keys[i] = SOLO[place];
            place = Math.clamp(place + random.nextInt(3) - 1, 0, SOLO.length - 1);
        }
        return keys;
    }

    /** A phrase that ends at home, on the first or the last key of the solo. */
    static int[] answer(Random random) {
        int[] keys = phrase(random);
        while (keys[8] != SOLO[0] && keys[8] != SOLO[5]) {
            keys = phrase(random);
        }
        return keys;
    }

    /** Eight notes in one bar, and then a long one. After that, the band is alone until the next phrase. */
    static void addPhrase(SimpleSound sound, int bar, int[] keys) {
        addLongShort(sound, bar, keys);
        sound.addAt(4 * bar + 4, 3, keys[8]);
    }

    private static void addLine(SimpleChart chart, String name, int bar, int[] keys) {
        for (int i = 0; i < keys.length; i++) {
            chart.addPoint(name, bar + 1 + i / 8.0, keys[i]);
        }
        chart.addPoint(name, bar + 2.75, keys[8]);
    }
}
