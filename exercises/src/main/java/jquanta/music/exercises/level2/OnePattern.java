package jquanta.music.exercises.level2;

import java.util.Arrays;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** The assignment is in exercises/docs/level-2/4_one_pattern/one_pattern.md. */
public class OnePattern {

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

    public static void main(String[] args) {
        // Your program starts here
    }

    /** The eight notes that Bach makes from five notes. */
    static int[] pattern(int[] five) {
        // TODO step 1
        return new int[0];
    }

    /** Adds one bar: the pattern, two times. */
    static void addBar(SimpleSound sound, int[] five) {
        // TODO step 2
    }

    /** How many keys two notes are apart, if you may move them by octaves. This is never more than 6. */
    static int distance(int one, int other) {
        int up = Math.floorMod(other - one, 12);
        return Math.min(up, 12 - up);
    }

    /** How many pairs of notes clash? */
    static int clashes(int[] five) {
        // TODO step 4
        return 0;
    }
}
