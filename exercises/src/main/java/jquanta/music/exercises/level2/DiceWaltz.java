package jquanta.music.exercises.level2;

import java.util.List;
import java.util.Random;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/** The assignment is in exercises/docs/level-2/6_dice_waltz/dice_waltz.md. */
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

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Throws two dice, and adds them up: 2 to 12. */
    static int throwDice(Random random) {
        // TODO step 1
        return 0;
    }

    /** Throws the dice for all 16 places, and looks up the bars in the table. */
    static int[] compose(Random random) {
        // TODO step 2
        return new int[16];
    }

    /** Adds everything that both hands play in bar number 1 to 176. */
    static void addBar(SimpleSound sound, double start, int number) {
        // TODO step 2
    }

    /** Which part of all notes in these bars belongs to the chord? 1 is all of them, and 0 is none. */
    static double fit(int[] numbers, Chord chord) {
        // TODO step 4
        return 0;
    }
}
