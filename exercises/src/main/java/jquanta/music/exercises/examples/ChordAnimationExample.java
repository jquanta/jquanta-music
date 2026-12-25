package jquanta.music.exercises.examples;

import static jquanta.music.PitchClass.*;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/// Shows chords on the circle of fifths, the way of every voice, and a curve for the tension. Click a chord to hear it.
public class ChordAnimationExample {

    static final Scale KEY = Scale.major(G);

    public static void main(String[] args) {
        create().show();
    }

    static ChordAnimation create() {
        ChordAnimation music = new ChordAnimation("Away from home, and back", KEY, 100);
        music.setInstrument(Instrument.GUITAR);

        // A whole row of chords at once. Java chooses the notes
        music.add(2, Progression.of(KEY, "I iii IV V7 I vi ii V7"));
        // One chord, with notes that you choose yourself
        music.add(4, Chord.major(G), List.of(G.inOctave(2), B.inOctave(3), G.inOctave(4), B.inOctave(4)));

        // The curve below the notes. You decide what tension means
        music.setTension(ChordAnimationExample::tension);
        return music;
    }

    /// Our own choice: G is home, and a chord with a seventh, such as D7, wants to go there the most.
    static double tension(Chord chord) {
        if (chord.equals(Chord.major(G))) {
            return 0;
        }
        return chord.quality() == ChordQuality.DOMINANT_SEVENTH ? 3 : 1;
    }
}
