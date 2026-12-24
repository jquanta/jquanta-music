package jquanta.music.exercises.level1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-1/2_bright_or_dark/bright_or_dark.md. */
public class BrightOrDark {

    static final int MIDDLE_C = 60;

    /** From each note of the scale to the next one. */
    static final int[] MAJOR = {2, 2, 1, 2, 2, 2, 1};
    static final int[] MINOR = {2, 1, 2, 2, 1, 2, 2};

    /** One note of a melody: its number in the scale, and how many beats it lasts. */
    record Tone(int number, double beats) { }

    /** The song Frère Jacques, without its last line. */
    static final List<Tone> SONG = List.of(
            new Tone(1, 1), new Tone(2, 1), new Tone(3, 1), new Tone(1, 1),
            new Tone(1, 1), new Tone(2, 1), new Tone(3, 1), new Tone(1, 1),
            new Tone(3, 1), new Tone(4, 1), new Tone(5, 2),
            new Tone(3, 1), new Tone(4, 1), new Tone(5, 2),
            new Tone(5, 0.5), new Tone(6, 0.5), new Tone(5, 0.5), new Tone(4, 0.5), new Tone(3, 1), new Tone(1, 1),
            new Tone(5, 0.5), new Tone(6, 0.5), new Tone(5, 0.5), new Tone(4, 0.5), new Tone(3, 1), new Tone(1, 1));

    public static void main(String[] args) {
        SimpleSound two = new SimpleSound(Instrument.PIANO, 60);
        two.add(2, 60, 64, 67);
        two.add(2, 60, 63, 67);
        two.play();

        listeningTest(new Random());

        Random random = new Random();
        int people = 100_000;
        int lucky = 0;
        for (int i = 0; i < people; i++) {
            if (rightByLuck(random) >= 9) {
                lucky++;
            }
        }
        System.out.println("Of " + people + " people who only guess, " + lucky + " have 9 or 10 right");

        // The middle note can be in more places
        SimpleSound middles = new SimpleSound(Instrument.PIANO, 60);
        for (int middle = 1; middle <= 6; middle++) {
            middles.add(2, MIDDLE_C, MIDDLE_C + middle, MIDDLE_C + 7);
        }
        middles.play();

        List<Integer> major = scale(MIDDLE_C, MAJOR);
        List<Integer> minor = scale(MIDDLE_C, MINOR);
        System.out.println("Major: " + major);
        System.out.println("Minor: " + minor);
        System.out.println("Other notes in the song: " + differences(major, minor) + " of " + SONG.size());
        for (int speed : new int[] {160, 70}) {
            song(major, speed).play();
            song(minor, speed).play();
        }
    }

    /** Plays ten chords, major or minor. You write down what you hear, and then it prints the answers. */
    static void listeningTest(Random random) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 60);
        List<String> answers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            int low = 55 + random.nextInt(12);
            boolean major = random.nextBoolean();
            sound.add(2, low, major ? low + 4 : low + 3, low + 7);
            sound.addRest(2);
            answers.add(major ? "bright" : "dark");
        }
        sound.play();
        System.out.println(answers);
    }

    /** How many of the ten answers are right, for somebody who hears nothing and tosses a coin. */
    static int rightByLuck(Random random) {
        int right = 0;
        for (int i = 0; i < 10; i++) {
            if (random.nextBoolean()) {
                right++;
            }
        }
        return right;
    }

    /** The eight notes from this key to the same note an octave higher. */
    static List<Integer> scale(int start, int[] steps) {
        List<Integer> scale = new ArrayList<>();
        int note = start;
        scale.add(note);
        for (int step : steps) {
            note = note + step;
            scale.add(note);
        }
        return scale;
    }

    static SimpleSound song(List<Integer> scale, double speed) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, speed);
        for (Tone tone : SONG) {
            sound.add(tone.beats(), scale.get(tone.number() - 1));
        }
        return sound;
    }

    /** How many notes of the song are on another key in the other scale. */
    static int differences(List<Integer> one, List<Integer> other) {
        int count = 0;
        for (Tone tone : SONG) {
            int place = tone.number() - 1;
            if (!one.get(place).equals(other.get(place))) {
                count++;
            }
        }
        return count;
    }
}
