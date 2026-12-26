package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.Remix;
import jquanta.music.pieces.Tune;
import jquanta.music.visuals.PieceMap;
import jquanta.music.visuals.PieceSound;

/** Solution of the exercise in exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md. */
public class CherryBlossoms {

    /** The whole song: 18 bars of 4 beats, for a singer and a koto. */
    static final Piece SAKURA = Pieces.get("folk/traditional/sakura");

    /** Only what the singer sings: 14 bars. */
    static final Piece TUNE = Remix.only(SAKURA, "Voice");

    public static void main(String[] args) {
        // Step 1: only listen
        // play(SAKURA);

        // Step 2: look at the map
        // showMap();

        // Step 3: change one thing
        // play(TUNE);
        // play(otherMood());
        // play(Remix.sameLengths(TUNE));
        // play(Remix.mixedUp(TUNE));
        // play(Remix.backwards(TUNE));

        // Step 4: your own tune
        new PieceMap(myTune()).show();

        // Extra challenges
        // new PieceMap(SAKURA).show();
        // play(onlyBlackKeys());
        // play(sakura("E2"));
        // play(sakura("F2"));
        // new PieceMap(myBrightTune()).show();
    }

    static void play(Piece piece) {
        PieceSound.of(piece, Instrument.GUITAR).play();
    }

    static void showMap() {
        PieceMap map = new PieceMap(TUNE);
        map.showByHeight();
        map.markTune("Voice", 3, 6);
        map.show();
    }

    /** Two other notes: G for F, and D for C. */
    static Piece otherMood() {
        return Remix.otherNotes(TUNE, "E F A B C", "E G A B D");
    }

    /** One way to do it: a small hill that you hear three times, a part that starts high, and an end. */
    static Piece myTune() {
        Tune tune = new Tune("My tune", 80);
        tune.setNotes("E F A B C");
        tune.addPart("A", "E E/F/ A2 | B A/F/ E2");
        tune.addPart("B", "c B A B | A/F/ E C2");
        tune.addPart("C", "F E/C/ B,2 | E4");
        tune.setPlan("AABAC");
        return tune.piece();
    }

    /** Extra challenge: the version with two other notes, one key lower. */
    static Piece onlyBlackKeys() {
        return Remix.otherNotes(TUNE, "E F A B C", "Eb Gb Ab Bb Db");
    }

    /** Extra challenge: Sakura in three parts. With "E2" it's the real one, and with "F2" it gets another end. */
    static Piece sakura(String lastNote) {
        Tune tune = new Tune("Sakura", 80);
        tune.setNotes("E F A B C");
        tune.addPart("A", "A A B2 | A A B2");
        tune.addPart("B", "A B c B | A B/A/ F2 | E C E F | E E/C/ B,2");
        tune.addPart("C", "z E F2 | B/A/ F " + lastNote);
        tune.setPlan("ABBAC");
        return tune.piece();
    }

    /** Extra challenge: the same plan with the other five notes. */
    static Piece myBrightTune() {
        Tune tune = new Tune("My bright tune", 80);
        tune.setNotes("E G A B D");
        tune.addPart("A", "E E/G/ A2 | B A/G/ E2");
        tune.addPart("B", "d B A B | A/G/ E D2");
        tune.addPart("C", "G E/D/ B,2 | E4");
        tune.setPlan("AABAC");
        return tune.piece();
    }
}
