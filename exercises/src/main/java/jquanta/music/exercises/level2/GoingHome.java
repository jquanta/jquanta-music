package jquanta.music.exercises.level2;

import static jquanta.music.PitchClass.*;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** The assignment is in exercises/docs/level-2/1_going_home/going_home.md. */
public class GoingHome {

    static final Scale KEY = Scale.major(C);
    static final Chord HOME = Chord.major(C);
    static final Chord G7 = new Chord(G, ChordQuality.DOMINANT_SEVENTH);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** How many keys you go from one note to the other, up or down, whichever is shorter. */
    static int distance(PitchClass one, PitchClass other) {
        int up = Math.floorMod(other.semitonesAboveC() - one.semitonesAboveC(), 12);
        return Math.min(up, 12 - up);
    }

    /** How many keys this note is from the closest note of the chord C. */
    static int distanceToHome(PitchClass note) {
        // TODO step 2
        return 0;
    }

    /** Are there two notes that are 6 keys apart? */
    static boolean hasTritone(Chord chord) {
        // TODO step 3
        return false;
    }

    /** Our own model of how strongly a chord pulls you home. */
    static int pull(Chord chord) {
        // TODO step 4
        return 0;
    }
}
