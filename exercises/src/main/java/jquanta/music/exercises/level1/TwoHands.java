package jquanta.music.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-1/4_two_hands/two_hands.md. */
public class TwoHands {

    /** The key for the right hand, a high one. */
    static final int RIGHT = 76;

    /** The key for the left hand, a low one. */
    static final int LEFT = 52;

    public static void main(String[] args) {
        // Steps 1 and 2: first each hand alone, and then together
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 30);
        addHand(sound, RIGHT, 3, 4);
        sound.play();
        together(3, 2, 30, 4).play();

        // Steps 3 and 4: the two hands, and the one rhythm that they make
        System.out.println(row(3, 6) + "\n" + row(2, 6) + "\n" + both(row(3, 6), row(2, 6)));

        // Step 5: other pairs
        SimpleChart chart = new SimpleChart("4 notes against 1 to 12 notes");
        chart.setXAxis("Notes in the other hand");
        chart.setYAxis("Steps in one round");
        for (int other = 1; other <= 12; other++) {
            System.out.println("4 against " + other + ": " + stepsFor(4, other) + " steps, "
                    + sounds(4, other) + " sounds");
            chart.addPoint("Steps", other, stepsFor(4, other));
        }
        chart.show();

        // Step 6: as fast as it goes, and then the two keys that are even faster
        together(3, 2, 500, 40).play();
        SimpleSound fifth = new SimpleSound(Instrument.STRINGS, 60);
        fifth.add(3, 57, 64);
        fifth.play();
    }

    /** Two hands together, with this many rounds per minute. */
    static SimpleSound together(int right, int left, double roundsPerMinute, int rounds) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, roundsPerMinute);
        addHand(sound, RIGHT, right, rounds);
        addHand(sound, LEFT, left, rounds);
        return sound;
    }

    /** Adds one hand, that plays this many notes in every round. One round lasts 1 beat. */
    static void addHand(SimpleSound sound, int key, int notes, int rounds) {
        double beats = 1.0 / notes;
        for (int i = 0; i < rounds * notes; i++) {
            sound.addAt(i * beats, beats, key);
        }
    }

    /** One round as text, with an x for every note, and a dot for a step without a note. */
    static String row(int notes, int steps) {
        String row = "";
        for (int step = 0; step < steps; step++) {
            row += step % (steps / notes) == 0 ? "x" : ".";
        }
        return row;
    }

    /** One row for both hands: an x if at least one of them plays. */
    static String both(String right, String left) {
        String row = "";
        for (int step = 0; step < right.length(); step++) {
            row += right.charAt(step) == 'x' || left.charAt(step) == 'x' ? "x" : ".";
        }
        return row;
    }

    /** The smallest number of steps in which both hands fit. */
    static int stepsFor(int right, int left) {
        int steps = 1;
        while (steps % right != 0 || steps % left != 0) {
            steps++;
        }
        return steps;
    }

    /** How many sounds do you hear in one round? Two notes at the same moment are one sound. */
    static int sounds(int right, int left) {
        int steps = stepsFor(right, left);
        return (int) both(row(right, steps), row(left, steps)).chars().filter(sign -> sign == 'x').count();
    }
}
