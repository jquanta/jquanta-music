package jquanta.music.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** The assignment is in exercises/docs/level-1/3_three_violins/three_violins.md. */
public class ThreeViolins {

    /** The low notes. They last one beat each, and then they start again. */
    static final int[] BASS = {50, 45, 47, 42, 43, 38, 43, 45};

    /** The start of the melody: four parts of 8 beats. In the last two parts, the notes are twice as fast. */
    static final int[][] MELODY = {
            {78, 76, 74, 73, 71, 69, 71, 73},
            {74, 73, 71, 69, 67, 66, 67, 64},
            {62, 66, 69, 67, 66, 62, 66, 64, 62, 59, 62, 69, 67, 71, 69, 67},
            {66, 62, 64, 73, 74, 78, 81, 69, 71, 67, 69, 66, 62, 74, 74, 73}
    };

    /** The chord that belongs to each note of the bass: D, A, Bm, F♯m, G, D, G and A. */
    static final int[][] CHORDS = {
            {62, 66, 69}, {57, 61, 64}, {59, 62, 66}, {54, 57, 61},
            {55, 59, 62}, {62, 66, 69}, {55, 59, 62}, {57, 61, 64}
    };

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Adds one violin, that starts at this beat and plays the whole melody. */
    static void addViolin(SimpleSound sound, double start) {
        // TODO step 2
    }

    /** Is this key one of the notes of the chord? It doesn't matter in which octave. */
    static boolean fits(int key, int[] chord) {
        // TODO step 4
        return false;
    }

    /** How many notes of the melody fit, if the violin starts this many beats after the bass? */
    static int howManyFit(int late) {
        // TODO step 5
        return 0;
    }
}
