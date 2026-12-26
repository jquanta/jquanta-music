package jquanta.music.exercises.level1;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import jquanta.music.visuals.PieceSheet;
import jquanta.music.visuals.PieceSound;

/** The assignment is in exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md. */
public class WhisperToStorm {

    /** How long the five notes of the rhythm last, in beats. */
    static final double[] BEATS = {1, 0.5, 0.5, 1, 1};

    /** The tune: eight times five keys. A 0 is a rest. */
    static final int[][] TUNE = {
            {52, 52, 52, 52, 52}, {52, 52, 52, 52, 52}, {52, 52, 54, 55, 55}, {55, 55, 55, 55, 0},
            {55, 55, 57, 59, 59}, {54, 54, 56, 57, 57}, {52, 52, 52, 52, 52}, {52, 54, 56, 57, 0}
    };

    /** What the whole orchestra plays: 96 bars of 2 beats, for seven voices. */
    static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Adds five notes with the rhythm long, short, short, long, long. They sound this many keys higher. A 0 is a rest. */
    static void addRhythm(SimpleSound sound, double start, int[] keys, int higher) {
        // TODO step 1
    }

    /** Adds the whole tune, so 32 beats. It sounds this many keys higher. */
    static void addTune(SimpleSound sound, double start, int higher) {
        // TODO step 2
    }

    /** Adds everything that one voice of the orchestra plays. */
    static void addVoice(SimpleSound sound, Voice voice) {
        for (TimedNotes moment : voice.notes()) {
            if (!moment.isRest()) {
                // TODO step 5
                sound.addAt(moment.start(), moment.beats(), Note.midi(moment.notes()));
            }
        }
    }

    /** How many notes does this voice start in this part of 8 bars? The first part is 0. Three notes together are three. */
    static int count(Voice voice, int part) {
        // TODO step 4
        return 0;
    }

    /** How loud the notes in this bar are, from 1 to 127. */
    static int loudness(int bar) {
        // TODO step 5
        return 80;
    }
}
