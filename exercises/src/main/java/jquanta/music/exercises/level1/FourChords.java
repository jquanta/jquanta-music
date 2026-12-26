package jquanta.music.exercises.level1;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** Solution of the exercise in exercises/docs/level-1/1_four_chords/four_chords.md. */
public class FourChords {

    /** The chords of this scale are blue in the picture. */
    static final Scale FAMILY = Scale.major(PitchClass.C);

    /** One row is in many songs. For the other one, a computer chose four chords at random. */
    static final String ROW_A = "D F# C A";
    static final String ROW_B = "C G Am F";

    /** The rows of step 3. Each one is row B with one change. */
    static final List<String> CHANGES = List.of("C G Am F", "Am F C G", "C G Em F", "C G A F", "C G F# F", "D A Bm G");

    public static void main(String[] args) {
        // Step 1: only listen
        System.out.println("Row A");
        row(ROW_A, FAMILY).play();
        System.out.println("Row B");
        row(ROW_B, FAMILY).play();

        // Step 2: look
        row(ROW_A, FAMILY).show();
        row(ROW_B, FAMILY).show();

        // Step 3: change something
        CHANGES.forEach(chords -> row(chords, FAMILY).show());
        // The last one fits as well, but in another family
        row("D A Bm G", Scale.major(PitchClass.D)).show();

        // Step 4: your own song
        mySong().show();
    }

    /** Four chords, twice. Every chord lasts 4 beats. */
    static ChordAnimation row(String chords, Scale family) {
        ChordAnimation music = new ChordAnimation(chords, family, 120);
        for (String name : (chords + " " + chords).split(" ")) {
            music.add(4, Chord.named(name));
        }
        return music;
    }

    /** Three chords of the family and one stranger, four times. Listen how E leads back to Am. */
    static ChordAnimation mySong() {
        String chords = "Am F C E";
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
