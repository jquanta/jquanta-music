package jquanta.music.exercises.level2;

import java.util.Locale;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-2/3_twelve_keys/twelve_keys.md. */
public class TwelveKeys {

    static final double OCTAVE = 2;
    static final double FIFTH = 3.0 / 2;
    static final double MAJOR_THIRD = 5.0 / 4;

    public static void main(String[] args) {
        // On the piano, 12 fifths of 7 keys end at the same key as 7 octaves of 12 keys
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
        for (int fifths = 0; fifths <= 12; fifths++) {
            sound.add(1, 24 + 7 * fifths);
        }
        sound.addRest(1);
        for (int octaves = 0; octaves <= 7; octaves++) {
            sound.add(1, 24 + 12 * octaves);
        }
        sound.play();

        System.out.println("12 fifths: " + Math.pow(FIFTH, 12));
        System.out.println("7 octaves: " + Math.pow(OCTAVE, 7));

        double closest = cents(OCTAVE);
        for (int fifths = 1; fifths <= 400; fifths++) {
            double miss = missAfter(fifths);
            if (Math.abs(miss) < closest) {
                closest = Math.abs(miss);
                System.out.printf(Locale.ROOT, "After %d fifths, you miss an octave by %.1f cents%n", fifths, miss);
            }
        }

        SimpleChart chart = new SimpleChart("How far is the best key from a pure note?");
        chart.setXAxis("Keys in an octave");
        chart.setYAxis("Distance (cents)");
        for (int keys = 5; keys <= 55; keys++) {
            chart.addPoint("Fifth", keys, Math.abs(miss(keys, FIFTH)));
            chart.addPoint("Major third", keys, Math.abs(miss(keys, MAJOR_THIRD)));
        }
        chart.show();
        for (int keys : new int[] {5, 7, 10, 12, 19, 20, 31, 53}) {
            System.out.printf(Locale.ROOT, "%d keys: fifth %.1f, major third %.1f%n", keys, miss(keys, FIFTH),
                    miss(keys, MAJOR_THIRD));
        }
        System.out.println("The first one that beats the fifth of 12 keys: " + firstBetterThan(12));
    }

    /** The size of a step between two notes. An octave has 1200 cents, and a step of one piano key has 100. */
    static double cents(double ratio) {
        return 1200 * Math.log(ratio) / Math.log(2);
    }

    /** After so many fifths, how far are you from the closest octave? More than 0 is too high. */
    static double missAfter(int fifths) {
        double height = fifths * cents(FIFTH);
        return height - 1200 * Math.round(height / 1200);
    }

    /** With so many equal keys in an octave, how far is the best key from this note? More than 0 is too high. */
    static double miss(int keys, double ratio) {
        double step = 1200.0 / keys;
        double pure = cents(ratio);
        return step * Math.round(pure / step) - pure;
    }

    /** The first number of keys, above this one, with a better fifth. */
    static int firstBetterThan(int keys) {
        int more = keys + 1;
        while (Math.abs(miss(more, FIFTH)) >= Math.abs(miss(keys, FIFTH))) {
            more++;
        }
        return more;
    }
}
