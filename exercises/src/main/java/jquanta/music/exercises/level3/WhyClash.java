package jquanta.music.exercises.level3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-3/2_why_clash/why_clash.md. */
public class WhyClash {

    /** The frequency of the C in the middle of the piano, in hertz. */
    static final double MIDDLE_C = 261.63;
    static final int TONES = 6;
    /** Each tone of a string is a bit weaker than the one below it. */
    static final double WEAKER = 0.88;

    /** One pure tone: how fast it vibrates, and how strong it is. */
    record Tone(double hertz, double strength) { }

    public static void main(String[] args) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 60);
        sound.add(2, 60, 67);
        sound.add(2, 60, 61);
        sound.add(2, 36, 40);
        sound.add(2, 60, 64);
        sound.play();

        SimpleChart pure = new SimpleChart("Two pure tones");
        pure.setXAxis("Difference (Hz)");
        pure.setYAxis("Roughness");
        for (double difference = 0; difference <= 200; difference++) {
            pure.addPoint("From 262 Hz", difference, roughness(new Tone(MIDDLE_C, 1), new Tone(MIDDLE_C + difference, 1)));
        }
        pure.show();

        SimpleChart strings = new SimpleChart("Two strings");
        strings.setXAxis("The second string vibrates ... times as fast");
        strings.setYAxis("Roughness");
        for (int i = 0; i <= 1100; i++) {
            double ratio = 1 + i / 1000.0;
            strings.addPoint("From 262 Hz", ratio, together(MIDDLE_C, ratio * MIDDLE_C));
        }
        strings.show();
        System.out.println("The dips: " + dips(MIDDLE_C));
        System.out.println("With tones 1, 3 and 5: " + dips(MIDDLE_C, 2.1, WhyClash::clarinet));
        System.out.println("With a new kind of string: " + dips(MIDDLE_C, 2.3, WhyClash::newString));

        for (int keys = 0; keys <= 12; keys++) {
            System.out.printf(Locale.ROOT, "%d keys: %.2f, and two octaves lower %.2f%n", keys, interval(60, keys),
                    interval(36, keys));
        }
        chords().forEach((name, keys) -> System.out.printf(Locale.ROOT, "%s: %.2f%n", name, chord(keys)));
    }

    static Map<String, int[]> chords() {
        Map<String, int[]> chords = new LinkedHashMap<>();
        chords.put("major", new int[] {60, 64, 67});
        chords.put("minor", new int[] {60, 63, 67});
        chords.put("augmented", new int[] {60, 64, 68});
        chords.put("diminished", new int[] {60, 63, 66});
        chords.put("dominant seventh", new int[] {60, 64, 67, 70});
        chords.put("three neighbors", new int[] {60, 61, 62});
        return chords;
    }

    /** How rough two pure tones sound together: the curve of Plomp and Levelt, with the numbers of Sethares. */
    static double roughness(Tone one, Tone other) {
        double low = Math.min(one.hertz(), other.hertz());
        double x = 0.24 / (0.0207 * low + 18.96) * Math.abs(one.hertz() - other.hertz());
        return Math.min(one.strength(), other.strength()) * 5 * (Math.exp(-3.51 * x) - Math.exp(-5.75 * x));
    }

    /** A string doesn't make one tone, but a whole ladder of them: 1, 2, 3, ... times as fast. */
    static List<Tone> string(double hertz) {
        List<Tone> tones = new ArrayList<>();
        for (int i = 1; i <= TONES; i++) {
            tones.add(new Tone(i * hertz, Math.pow(WEAKER, i - 1)));
        }
        return tones;
    }

    /** The extra challenge: only the tones 1, 3 and 5, a bit like a clarinet. */
    static List<Tone> clarinet(double hertz) {
        List<Tone> tones = string(hertz);
        return List.of(tones.get(0), tones.get(2), tones.get(4));
    }

    /** The extra challenge: a string that doesn't exist, with tones that are 1, 2.1, 3.2 and 4.3 times as fast. */
    static List<Tone> newString(double hertz) {
        List<Tone> tones = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            tones.add(new Tone((1 + 1.1 * i) * hertz, Math.pow(WEAKER, i)));
        }
        return tones;
    }

    static double together(double... strings) {
        return together(WhyClash::string, strings);
    }

    /** All tones together: every pair of tones counts once. */
    static double together(DoubleFunction<List<Tone>> kind, double... strings) {
        List<Tone> tones = new ArrayList<>();
        for (double hertz : strings) {
            tones.addAll(kind.apply(hertz));
        }
        double sum = 0;
        for (int i = 0; i < tones.size(); i++) {
            for (int j = i + 1; j < tones.size(); j++) {
                sum += roughness(tones.get(i), tones.get(j));
            }
        }
        return sum;
    }

    /** The frequency of a key on the piano. Key 69 is an A, with 440 hertz. */
    static double hertz(int key) {
        return 440 * Math.pow(2, (key - 69) / 12.0);
    }

    static double interval(int low, int keys) {
        return chord(low, low + keys);
    }

    /** The roughness of these keys together. What each string does on its own doesn't count. */
    static double chord(int... keys) {
        double[] strings = new double[keys.length];
        double alone = 0;
        for (int i = 0; i < keys.length; i++) {
            strings[i] = hertz(keys[i]);
            alone += together(strings[i]);
        }
        return together(strings) - alone;
    }

    /** Where the curve goes down and then up again, between 1 and 2.1 times as fast. */
    static List<Double> dips(double low) {
        return dips(low, 2.1, WhyClash::string);
    }

    static List<Double> dips(double low, double highest, DoubleFunction<List<Tone>> kind) {
        List<Double> dips = new ArrayList<>();
        for (int i = 1; i < Math.round((highest - 1) * 1000); i++) {
            double here = together(kind, low, low * (1 + i / 1000.0));
            if (here < together(kind, low, low * (1 + (i - 1) / 1000.0))
                    && here < together(kind, low, low * (1 + (i + 1) / 1000.0))) {
                dips.add(1 + i / 1000.0);
            }
        }
        return dips;
    }
}
