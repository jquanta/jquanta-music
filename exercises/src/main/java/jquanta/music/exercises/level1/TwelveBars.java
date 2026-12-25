package jquanta.music.exercises.level1;

import jquanta.common.sound.SimpleSound;

/** The assignment is in exercises/docs/level-1/5_twelve_bars/twelve_bars.md. */
public class TwelveBars {

    /** The lowest key of chord 1. Everything else is counted from here. */
    static final int HOME = 48;

    /** The bass of one bar: eight notes, as a number of keys above the lowest key of the chord. */
    static final int[] WALK = {0, 4, 7, 9, 10, 9, 7, 4};

    public static void main(String[] args) {
        // Your program starts here
    }

    /** The four keys of chord 1, 4 or 5. */
    static int[] chord(int number) {
        // TODO step 1
        return new int[0];
    }

    /** Adds eight notes in one bar: long, short, long, short, and so on. */
    static void addLongShort(SimpleSound sound, int bar, int[] keys) {
        // TODO step 3
    }

    /** Is this key one of the notes of the chord? It doesn't matter in which octave. */
    static boolean fits(int key, int[] chord) {
        // TODO step 4
        return false;
    }
}
