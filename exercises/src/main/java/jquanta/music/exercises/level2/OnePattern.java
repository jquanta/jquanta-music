package jquanta.music.exercises.level2;

import java.util.Arrays;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-2/4_one_pattern/one_pattern.md. */
public class OnePattern {

    static final int BEATS_PER_MINUTE = 66;

    /** The first 32 bars. Bach needs only five notes for each of them, from low to high. */
    static final int[][] BARS = {
            {60, 64, 67, 72, 76}, {60, 62, 69, 74, 77}, {59, 62, 67, 74, 77}, {60, 64, 67, 72, 76},
            {60, 64, 69, 76, 81}, {60, 62, 66, 69, 74}, {59, 62, 67, 74, 79}, {59, 60, 64, 67, 72},
            {57, 60, 64, 67, 72}, {50, 57, 62, 66, 72}, {55, 59, 62, 67, 71}, {55, 58, 64, 67, 73},
            {53, 57, 62, 69, 74}, {53, 56, 62, 65, 71}, {52, 55, 60, 67, 72}, {52, 53, 57, 60, 65},
            {50, 53, 57, 60, 65}, {43, 50, 55, 59, 65}, {48, 52, 55, 60, 64}, {48, 55, 58, 60, 64},
            {41, 53, 57, 60, 64}, {42, 48, 57, 60, 63}, {44, 53, 59, 60, 62}, {43, 53, 55, 59, 62},
            {43, 52, 55, 60, 64}, {43, 50, 55, 60, 65}, {43, 50, 55, 59, 65}, {43, 51, 57, 60, 66},
            {43, 52, 55, 60, 67}, {43, 50, 55, 60, 65}, {43, 50, 55, 59, 65}, {36, 48, 55, 58, 64}
    };

    /** The last three bars don't have the pattern. The first two have 16 notes, and the last one is a chord. */
    static final int[] BAR_33 = {36, 48, 53, 57, 60, 65, 60, 57, 60, 57, 53, 57, 53, 50, 53, 50};
    static final int[] BAR_34 = {36, 47, 67, 71, 74, 77, 74, 71, 74, 71, 67, 71, 62, 65, 64, 62};
    static final int[] LAST_CHORD = {36, 48, 64, 67, 72};

    /** The extra challenge: a bar with a G in the bass, between bars 22 and 23. These five notes are our own choice. */
    static final int[] EXTRA_BAR = {43, 51, 55, 60, 63};

    public static void main(String[] args) {
        wholePiece().play();

        // The same piece without the pattern: one chord for each bar
        SimpleSound chords = new SimpleSound(Instrument.PIANO, BEATS_PER_MINUTE);
        for (int[] five : BARS) {
            chords.add(1, five);
        }
        chords.play();

        SimpleChart tension = new SimpleChart("Tension in the Prelude");
        tension.setXAxis("Bar");
        tension.setYAxis("Pairs that clash");
        SimpleChart bass = new SimpleChart("The lowest note");
        bass.setXAxis("Bar");
        bass.setYAxis("Key on the piano");
        for (int i = 0; i < BARS.length; i++) {
            System.out.println("Bar " + (i + 1) + ": " + clashes(BARS[i]) + " pairs clash, and the lowest note is " + BARS[i][0]);
            tension.addPoint("Clashes", i + 1, clashes(BARS[i]));
            bass.addPoint("Lowest note", i + 1, BARS[i][0]);
        }
        tension.show();
        bass.show();

        // Which bars are the same as an earlier one, but higher or lower?
        for (int late = 0; late < BARS.length; late++) {
            for (int early = 0; early < late; early++) {
                if (sameShape(BARS[early], BARS[late])) {
                    int keys = BARS[late][0] - BARS[early][0];
                    System.out.println("Bar " + (late + 1) + " is bar " + (early + 1) + ", moved by " + keys + " keys");
                }
            }
        }

        // Your own piece: the four chords of many pop songs
        int[][] own = {{48, 55, 60, 64, 67}, {43, 55, 59, 62, 67}, {45, 52, 60, 64, 69}, {41, 53, 57, 60, 65}};
        SimpleSound song = new SimpleSound(Instrument.PIANO, BEATS_PER_MINUTE);
        for (int[] five : own) {
            addBar(song, five);
        }
        song.add(4, 48, 55, 60, 64, 72);
        song.play();
    }

    static SimpleSound wholePiece() {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, BEATS_PER_MINUTE);
        for (int[] five : BARS) {
            addBar(sound, five);
        }
        for (int[] bar : new int[][] {BAR_33, BAR_34}) {
            for (int note : bar) {
                sound.add(0.25, note);
            }
        }
        sound.add(4, LAST_CHORD);
        return sound;
    }

    /** The eight notes that Bach makes from five notes. */
    static int[] pattern(int[] five) {
        return new int[] {five[0], five[1], five[2], five[3], five[4], five[2], five[3], five[4]};
    }

    /** Adds one bar: the pattern, two times. The two lowest notes sound until the pattern starts again. */
    static void addBar(SimpleSound sound, int[] five) {
        int[] notes = pattern(five);
        for (int half = 0; half < 2; half++) {
            double start = sound.beats();
            for (int i = 0; i < notes.length; i++) {
                double beats = i < 2 ? 2 - 0.25 * i : 0.25;
                sound.addAt(start + 0.25 * i, beats, notes[i]);
            }
        }
    }

    /** How many keys two notes are apart, if you may move them by octaves. This is never more than 6. */
    static int distance(int one, int other) {
        int up = Math.floorMod(other - one, 12);
        return Math.min(up, 12 - up);
    }

    /** How many pairs of notes clash? They do if they are 1, 2 or 6 keys apart. */
    static int clashes(int[] five) {
        // The same note in two octaves counts once
        int[] notes = Arrays.stream(five).map(note -> note % 12).distinct().toArray();
        int pairs = 0;
        for (int i = 0; i < notes.length; i++) {
            for (int j = i + 1; j < notes.length; j++) {
                int distance = distance(notes[i], notes[j]);
                if (distance == 1 || distance == 2 || distance == 6) {
                    pairs++;
                }
            }
        }
        return pairs;
    }

    /** Is one bar the same as the other, but with every note moved by the same number of keys? */
    static boolean sameShape(int[] one, int[] other) {
        for (int i = 0; i < one.length; i++) {
            if (other[i] - one[i] != other[0] - one[0]) {
                return false;
            }
        }
        return true;
    }
}
