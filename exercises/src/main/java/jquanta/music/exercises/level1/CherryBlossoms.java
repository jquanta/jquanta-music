package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.Remix;
import jquanta.music.pieces.Tune;
import jquanta.music.visuals.PieceMap;
import jquanta.music.visuals.PieceSound;

/** The assignment is in exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md. */
public class CherryBlossoms {

    /** The whole song: 18 bars of 4 beats, for a singer and a koto. */
    static final Piece SAKURA = Pieces.get("folk/traditional/sakura");

    /** Only what the singer sings: 14 bars. */
    static final Piece TUNE = Remix.only(SAKURA, "Voice");

    public static void main(String[] args) {
        // Step 1: only listen
        play(SAKURA);

        // Step 2: look at the map
        // showMap();

        // Step 3: change one thing
        // play(TUNE);
        // play(Remix.otherNotes(TUNE, "E F A B C", "E G A B D"));
        // play(Remix.sameLengths(TUNE));
        // play(Remix.mixedUp(TUNE));
        // play(Remix.backwards(TUNE));

        // Step 4: your own tune
        // new PieceMap(myTune()).show();
    }

    static void play(Piece piece) {
        PieceSound.of(piece, Instrument.GUITAR).play();
    }

    static void showMap() {
        PieceMap map = new PieceMap(TUNE);
        map.showByHeight();
        // map.markTune("Voice", 3, 6);
        map.show();
    }

    /** A tune with five notes. The plan tells which part comes when. */
    static Piece myTune() {
        Tune tune = new Tune("My tune", 80);
        tune.setNotes("E F A B C");
        tune.addPart("A", "E E E E | E E E E");
        tune.addPart("B", "A A A A | A A A A");
        tune.setPlan("AB");
        return tune.piece();
    }
}
