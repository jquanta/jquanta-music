package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.music.pieces.Layers;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.visuals.PieceMap;
import jquanta.music.visuals.PieceSound;

/** The assignment is in exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md. */
public class WhisperToStorm {

    /** What the whole orchestra plays: 96 bars of 2 beats, for seven voices. */
    static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    public static void main(String[] args) {
        // Step 1: only listen
        PieceSound.of(ALLEGRETTO, Instrument.STRINGS).play();

        // Steps 2 and 3: look at the map
        // showMap();

        // Step 4: your own storm
        // new PieceMap(myStorm()).show();
    }

    static void showMap() {
        PieceMap map = new PieceMap(ALLEGRETTO);
        // map.markTune("Viola", 1, 24);
        map.show();
    }

    /** Four chords, five times. Every sign is one round: . is silent, x is the rhythm, - is a long note, * is fast notes. */
    static Piece myStorm() {
        Layers storm = new Layers("My storm", 100);
        storm.setChords("Am", "F", "C", "G");
        storm.setRhythm(1, 0.5, 0.5, 1, 1);
        storm.setLoudness("mf", "mf", "mf", "mf", "mf");
        storm.addVoice("Cello",    "xxxxx");
        storm.addVoice("Viola",    "xxxxx");
        storm.addVoice("Violin 2", "xxxxx");
        storm.addVoice("Violin 1", "xxxxx");
        storm.addVoice("Flute",    "xxxxx");
        return storm.piece();
    }
}
