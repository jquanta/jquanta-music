package jquanta.music.exercises.level2;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/** Solution of the exercise in exercises/docs/level-2/6_dice_waltz/dice_waltz.md. */
public class DiceWaltz {

    /** All 176 bars, one after the other. Every bar has 3 beats. */
    static final Piece BARS = Pieces.get("classical/unknown/dice_waltz");

    /** Which bar do you play? One row for each throw, from 2 to 12, and one column for each place in the waltz, from 1 to 16. */
    static final int[][] TABLE = {
            { 96,  22, 141,  41, 105, 122,  11,  30,  70, 121,  26,   9, 112,  49, 109,  14},
            { 32,   6, 128,  63, 146,  46, 134,  81, 117,  39, 126,  56, 174,  18, 116,  83},
            { 69,  95, 158,  13, 153,  55, 110,  24,  66, 139,  15, 132,  73,  58, 145,  79},
            { 40,  17, 113,  85, 161,   2, 159, 100,  90, 176,   7,  34,  67, 160,  52, 170},
            {148,  74, 163,  45,  80,  97,  36, 107,  25, 143,  64, 125,  76, 136,   1,  93},
            {104, 157,  27, 167, 154,  68, 118,  91, 138,  71, 150,  29, 101, 162,  23, 151},
            {152,  60, 171,  53,  99, 133,  21, 127,  16, 155,  57, 175,  43, 168,  89, 172},
            {119,  84, 114,  50, 140,  86, 169,  94, 120,  88,  48, 166,  51, 115,  72, 111},
            { 98, 142,  42, 156,  75, 129,  62, 123,  65,  77,  19,  82, 137,  38, 149,   8},
            {  3,  87, 165,  61, 135,  47, 147,  33, 102,   4,  31, 164, 144,  59, 173,  78},
            { 54, 130,  10, 103,  28,  37, 106,   5,  35,  20, 108,  92,  12, 124,  44, 131}};

    /** Three chords. Which one fits at which place? */
    static final List<Chord> CHORDS = List.of(Chord.major(PitchClass.C), new Chord(PitchClass.G, ChordQuality.DOMINANT_SEVENTH),
            new Chord(PitchClass.D, ChordQuality.DOMINANT_SEVENTH));

    /** Step 6: six ways to play the three notes of a chord, one for each side of the die. */
    static final int[][] PATTERNS = {{0, 1, 2}, {2, 1, 0}, {0, 2, 1}, {1, 0, 2}, {2, 0, 1}, {1, 2, 1}};

    public static void main(String[] args) {
        Random random = new Random();

        // Step 1: throw the dice 36,000 times
        int[] counts = new int[13];
        for (int i = 0; i < 36_000; i++) {
            counts[throwDice(random)]++;
        }
        for (int dice = 2; dice <= 12; dice++) {
            System.out.println(dice + ": " + counts[dice]);
        }

        // Step 2: a waltz that is probably new
        int[] waltz = compose(random);
        System.out.println(Arrays.toString(waltz));
        sound(waltz).play();

        // Step 3: how many waltzes are there?
        System.out.println(waltzes() + " waltzes, " + yearsToHear(waltzes()) + " years");
        System.out.println(differentWaltzes() + " really different ones");

        // Step 4: the secret plan
        for (int place = 1; place <= 16; place++) {
            Chord chord = bestChord(place);
            System.out.println("Place " + place + ": " + chord + ", " + Math.round(100 * fit(column(place), chord)) + "%");
        }

        // Step 5: no table
        sound(anyBars(random)).play();
        chart().show();

        // Step 6: our own dice game
        ownWaltz(random).play();
    }

    /** Throws two dice, and adds them up: 2 to 12. */
    static int throwDice(Random random) {
        return random.nextInt(6) + 1 + random.nextInt(6) + 1;
    }

    /** Throws the dice for all 16 places, and looks up the bars in the table. */
    static int[] compose(Random random) {
        int[] numbers = new int[16];
        for (int place = 0; place < 16; place++) {
            numbers[place] = TABLE[throwDice(random) - 2][place];
        }
        return numbers;
    }

    /** Adds everything that both hands play in bar number 1 to 176. */
    static void addBar(SimpleSound sound, double start, int number) {
        double shift = start - 3 * (number - 1);
        for (Voice hand : BARS.voices()) {
            for (TimedNotes moment : BARS.bar(hand, number)) {
                if (!moment.isRest()) {
                    sound.addAt(moment.start() + shift, moment.beats(), Note.midi(moment.notes()));
                }
            }
        }
    }

    /** These bars, one after the other. */
    static SimpleSound sound(int[] numbers) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, BARS.beatsPerMinute());
        for (int i = 0; i < numbers.length; i++) {
            addBar(sound, 3 * i, numbers[i]);
        }
        return sound;
    }

    /** Eleven possible throws for each of the 16 places. */
    static long waltzes() {
        long count = 1;
        for (int place = 1; place <= 16; place++) {
            count *= 11;
        }
        return count;
    }

    /** For each place, how many bars really sound different? Multiply these numbers. */
    static long differentWaltzes() {
        long count = 1;
        for (int place = 1; place <= 16; place++) {
            count *= different(column(place));
        }
        return count;
    }

    /** How many of these bars have different notes? */
    static int different(int[] numbers) {
        Set<String> bars = new HashSet<>();
        for (int number : numbers) {
            StringBuilder text = new StringBuilder();
            for (Voice hand : BARS.voices()) {
                for (TimedNotes moment : BARS.bar(hand, number)) {
                    text.append(moment.notes()).append(moment.beats()).append(' ');
                }
                text.append('/');
            }
            bars.add(text.toString());
        }
        return bars.size();
    }

    /** One waltz lasts 16 seconds. */
    static long yearsToHear(long waltzes) {
        return waltzes * 16 / (365 * 24 * 60 * 60);
    }

    /** The eleven bars that you can get at this place. */
    static int[] column(int place) {
        int[] numbers = new int[11];
        for (int row = 0; row < 11; row++) {
            numbers[row] = TABLE[row][place - 1];
        }
        return numbers;
    }

    /** Which part of all notes in these bars belongs to the chord? 1 is all of them, and 0 is none. */
    static double fit(int[] numbers, Chord chord) {
        int all = 0;
        int inChord = 0;
        for (int number : numbers) {
            for (Voice hand : BARS.voices()) {
                for (TimedNotes moment : BARS.bar(hand, number)) {
                    for (Note note : moment.notes()) {
                        all++;
                        if (chord.hasSoundOf(note.pitchClass())) {
                            inChord++;
                        }
                    }
                }
            }
        }
        return (double) inChord / all;
    }

    /** The chord with the most notes in the eleven bars of this place. */
    static Chord bestChord(int place) {
        Chord best = CHORDS.getFirst();
        for (Chord chord : CHORDS) {
            if (fit(column(place), chord) > fit(column(place), best)) {
                best = chord;
            }
        }
        return best;
    }

    /** Sixteen bars from anywhere in the table. */
    static int[] anyBars(Random random) {
        return random.ints(16, 1, 177).toArray();
    }

    /** How well do the bars of one place fit its chord, and how well do all 176 bars fit it? */
    static SimpleChart chart() {
        int[] all = new int[176];
        for (int i = 0; i < 176; i++) {
            all[i] = i + 1;
        }
        SimpleChart chart = new SimpleChart("How many notes belong to the chord?");
        chart.setXAxis("Place in the waltz");
        chart.setYAxis("Percent of the notes");
        for (int place = 1; place <= 16; place++) {
            chart.addPoint("The 11 bars for this place", place, 100 * fit(column(place), bestChord(place)));
            chart.addPoint("All 176 bars", place, 100 * fit(all, bestChord(place)));
        }
        return chart;
    }

    /** Our own dice game: the chords are fixed, and one die chooses how to play each of them. */
    static SimpleSound ownWaltz(Random random) {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 160);
        double beat = 0;
        for (Chord chord : Progression.of(Scale.major(PitchClass.C), "I vi IV V I IV V I").chords()) {
            int[] keys = Note.midi(chord.notes(4));
            sound.addAt(beat, 3, keys[0] - 12);
            for (int i : PATTERNS[random.nextInt(6)]) {
                sound.addAt(beat, 1, keys[i] + 12);
                beat++;
            }
        }
        return sound;
    }
}
