package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** The assignment is in exercises/docs/level-1/1_four_chords/four_chords.md. */
public class FourChords {

    /** The chords of this scale are blue in the picture. */
    static final Scale FAMILY = Scale.major(PitchClass.C);

    /** One row is in many songs. For the other one, a computer chose four chords at random. */
    static final String ROW_A = "D F# C A";
    static final String ROW_B = "C G Am F";

    public static void main(String[] args) {
        // Step 1: only listen
        System.out.println("Row A");
        row(ROW_A).play();
        System.out.println("Row B");
        row(ROW_B).play();

        // Step 2: look
        // row(ROW_A).show();
        // row(ROW_B).show();

        // Step 3: change something
        // row("C G Am F").show();

        // Step 4: your own song
        // mySong().show();
    }

    /** Four chords, twice. Every chord lasts 4 beats. */
    static ChordAnimation row(String chords) {
        ChordAnimation music = new ChordAnimation(chords, FAMILY, 120);
        for (String name : (chords + " " + chords).split(" ")) {
            music.add(4, Chord.named(name));
        }
        return music;
    }

    /** Your four chords, four times. */
    static ChordAnimation mySong() {
        String chords = "C C C C";
        ChordAnimation song = new ChordAnimation("My song", FAMILY, 100);
        song.setInstrument(Instrument.PIANO);
        for (int round = 1; round <= 4; round++) {
            for (String name : chords.split(" ")) {
                song.add(4, Chord.named(name));
            }
        }
        return song;
    }
}
