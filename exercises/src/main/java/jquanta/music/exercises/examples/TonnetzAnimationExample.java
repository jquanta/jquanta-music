package jquanta.music.exercises.examples;

import static jquanta.music.PitchClass.*;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.visuals.TonnetzAnimation;

/// Walks around one note on Euler's map. All six triangles touch the same C, so you hear a C in every chord. Click a triangle
/// to hear it.
public class TonnetzAnimationExample {

    /// Every chord has two notes in common with the next one. The last chord is the first one again.
    static final List<Chord> WALK = List.of(Chord.major(C), Chord.minor(A), Chord.major(F), Chord.minor(F),
            Chord.major(A_FLAT), Chord.minor(C), Chord.major(C));

    public static void main(String[] args) {
        create().show();
    }

    static TonnetzAnimation create() {
        TonnetzAnimation map = new TonnetzAnimation("Around the note C", 80);
        map.setInstrument(Instrument.STRINGS);
        for (Chord chord : WALK) {
            map.add(2, chord);
        }
        return map;
    }
}
