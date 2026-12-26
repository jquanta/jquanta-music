package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.music.pieces.Layers;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.visuals.PieceMap;
import jquanta.music.visuals.PieceSound;

/** Solution of the exercise in exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md. */
public class WhisperToStorm {

    /** What the whole orchestra plays: 96 bars of 2 beats, for seven voices. */
    static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    public static void main(String[] args) {
        // Step 1: only listen
        // PieceSound.of(ALLEGRETTO, Instrument.STRINGS).play();

        // Steps 2 and 3: look at the map
        showMap();

        // Step 4: your own storm
        // new PieceMap(myStorm()).show();

        // Extra challenges
        // new PieceMap(backwards()).show();
        // showTwoAgainstThree();
        // new PieceMap(Pieces.get("classical/bach/prelude_in_c")).show();
    }

    static void showMap() {
        PieceMap map = new PieceMap(ALLEGRETTO);
        map.markTune("Viola", 1, 24);
        map.show();
    }

    /** One way to do it: the voices join one by one, get more notes, and it gets softer before it gets loud. */
    static Piece myStorm() {
        Layers storm = new Layers("My storm", 100);
        storm.setChords("Am", "F", "C", "G");
        storm.setRhythm(1, 0.5, 0.5, 1, 1);
        storm.setLoudness("p", "pp", "p", "f", "ff");
        storm.addVoice("Cello",    "xxxxx");
        storm.addVoice("Viola",    ".xx**");
        storm.addVoice("Violin 2", "..-**");
        storm.addVoice("Violin 1", "...x*");
        storm.addVoice("Flute",    "....x");
        return storm.piece();
    }

    /** Extra challenge: every plan from right to left. */
    static Piece backwards() {
        Layers storm = new Layers("After the storm", 100);
        storm.setChords("Am", "F", "C", "G");
        storm.setRhythm(1, 0.5, 0.5, 1, 1);
        storm.setLoudness("ff", "f", "p", "pp", "p");
        storm.addVoice("Cello",    "xxxxx");
        storm.addVoice("Viola",    "**xx.");
        storm.addVoice("Violin 2", "**-..");
        storm.addVoice("Violin 1", "*x...");
        storm.addVoice("Flute",    "x....");
        return storm.piece();
    }

    /** Extra challenge: only the voice with two notes in a beat, and the one with three. */
    static void showTwoAgainstThree() {
        PieceMap map = new PieceMap(ALLEGRETTO);
        map.playOnly("Violin 2", "Cello 1");
        map.startAtBar(73);
        map.show();
    }
}
