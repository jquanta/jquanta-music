package jquanta.music.exercises.level1;

import jquanta.common.sound.SimpleSound;

/** The assignment is in exercises/docs/level-1/4_two_hands/two_hands.md. */
public class TwoHands {

    /** The key for the right hand, a high one. */
    static final int RIGHT = 76;

    /** The key for the left hand, a low one. */
    static final int LEFT = 52;

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Adds one hand, that plays this many notes in every round. One round lasts 1 beat. */
    static void addHand(SimpleSound sound, int key, int notes, int rounds) {
        // TODO step 1
    }

    /** One round as text, with an x for every note, and a dot for a step without a note. */
    static String row(int notes, int steps) {
        // TODO step 3
        return "";
    }

    /** The smallest number of steps in which both hands fit. */
    static int stepsFor(int right, int left) {
        // TODO step 5
        return 0;
    }
}
