package jquanta.music.exercises.level2;

import java.util.List;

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

/** The assignment is in exercises/docs/level-2/5_four_notes/four_notes.md. */
public class FourNotes {

    /** The first 21 bars. Every bar has 2 beats. */
    static final Piece OPENING = Pieces.get("classical/beethoven/symphony_5_opening");

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Adds three short notes and a long one. The first note starts half a beat after this beat. */
    static void addMotif(SimpleSound sound, double beat, int shortKey, int longKey, double longBeats) {
        // TODO step 1
    }

    /** Adds everything that one voice plays. */
    static void addVoice(SimpleSound sound, Voice voice) {
        // TODO step 2
    }

    /** Does a motif start at place i in this list: short, short, short, long? */
    static boolean isMotif(List<TimedNotes> notes, int i) {
        // TODO step 3
        return false;
    }

    /** One sign for every bar: # if this voice starts a motif in that bar, and a dot if not. */
    static String row(Voice voice) {
        // TODO step 5
        return "";
    }
}
