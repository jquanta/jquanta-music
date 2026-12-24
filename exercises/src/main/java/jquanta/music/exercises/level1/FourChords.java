package jquanta.music.exercises.level1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** Solution of the exercise in exercises/docs/level-1/1_four_chords/four_chords.md. */
public class FourChords {

    /** The C in the middle of the piano. */
    static final int MIDDLE_C = 60;
    static final int KEYS_IN_AN_OCTAVE = 12;

    /** From each note of the scale to the next one: 2 keys, or 1. */
    static final int[] STEPS = {2, 2, 1, 2, 2, 2, 1};

    enum Kind { MAJOR, MINOR, OTHER }

    /** Three notes that sound together. */
    record Triad(int low, int middle, int high) {

        Kind kind() {
            int first = middle - low;
            int second = high - middle;
            if (first == 4 && second == 3) {
                return Kind.MAJOR;
            }
            if (first == 3 && second == 4) {
                return Kind.MINOR;
            }
            return Kind.OTHER;
        }
    }

    public static void main(String[] args) {
        List<Integer> scale = scale(MIDDLE_C);
        System.out.println("The scale: " + scale.subList(0, 8));
        SimpleSound notes = new SimpleSound(Instrument.PIANO, 120);
        for (int note : scale.subList(0, 8)) {
            notes.add(1, note);
        }
        notes.play();

        for (int number = 1; number <= 7; number++) {
            Triad chord = chord(scale, number);
            System.out.println("Chord " + number + ": " + chord + " " + chord.kind());
        }

        List<Triad> four = List.of(chord(scale, 1), chord(scale, 5), chord(scale, 6), chord(scale, 4));
        play(four);

        Random random = new Random();
        play(randomRow(random));

        int rows = 100_000;
        int inOneKey = 0;
        for (int i = 0; i < rows; i++) {
            if (fitInOneScale(randomRow(random))) {
                inOneKey++;
            }
        }
        System.out.println("Of " + rows + " random rows, " + inOneKey + " fit in one scale");

        Scale key = Scale.major(PitchClass.C);
        ChordAnimation music = new ChordAnimation("Four chords", key, 100);
        for (int i = 0; i < 4; i++) {
            music.add(4, Progression.of(key, "I V vi IV"));
        }
        music.show();
    }

    /** Two octaves of the major scale that starts at this key. */
    static List<Integer> scale(int start) {
        List<Integer> scale = new ArrayList<>();
        int note = start;
        for (int octave = 0; octave < 2; octave++) {
            for (int step : STEPS) {
                scale.add(note);
                note = note + step;
            }
        }
        return scale;
    }

    /** Take a note of the scale, skip one, take one, skip one, take one. The first chord has number 1. */
    static Triad chord(List<Integer> scale, int number) {
        int first = number - 1;
        return new Triad(scale.get(first), scale.get(first + 2), scale.get(first + 4));
    }

    static void play(List<Triad> chords) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 100);
        for (Triad chord : chords) {
            sound.add(4, chord.low(), chord.middle(), chord.high());
        }
        sound.play();
    }

    /** A major or a minor chord that starts at one of the 12 keys. There are 24 of them. */
    static Triad randomChord(Random random) {
        int low = MIDDLE_C + random.nextInt(KEYS_IN_AN_OCTAVE);
        int middle = random.nextBoolean() ? low + 4 : low + 3;
        return new Triad(low, middle, low + 7);
    }

    static List<Triad> randomRow(Random random) {
        return List.of(randomChord(random), randomChord(random), randomChord(random), randomChord(random));
    }

    /** Is there a major scale that has all the notes of these chords? */
    static boolean fitInOneScale(List<Triad> chords) {
        for (int start = 0; start < KEYS_IN_AN_OCTAVE; start++) {
            boolean allFit = true;
            for (Triad chord : chords) {
                allFit = allFit && isInScale(chord.low(), start) && isInScale(chord.middle(), start)
                        && isInScale(chord.high(), start);
            }
            if (allFit) {
                return true;
            }
        }
        return false;
    }

    /** Is this note in the major scale from this start? A scale repeats after 12 keys. */
    static boolean isInScale(int note, int start) {
        int distance = (note - start) % KEYS_IN_AN_OCTAVE;
        return List.of(0, 2, 4, 5, 7, 9, 11).contains(distance);
    }
}
