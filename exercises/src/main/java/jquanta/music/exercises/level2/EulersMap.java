package jquanta.music.exercises.level2;

import static jquanta.music.PitchClass.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;
import jquanta.music.visuals.TonnetzAnimation;

/** The assignment is in exercises/docs/level-2/2_eulers_map/eulers_map.md. */
public class EulersMap {

    /** The 12 keys of the piano, each with one name. */
    static final List<PitchClass> KEYS = List.of(C, C_SHARP, D, E_FLAT, E, F, F_SHARP, G, A_FLAT, A, B_FLAT, B);

    /** All 24 major and minor chords. */
    static final List<Chord> CHORDS = allChords();

    public static void main(String[] args) {
        // Your program starts here
    }

    private static List<Chord> allChords() {
        List<Chord> all = new ArrayList<>();
        for (PitchClass root : KEYS) {
            all.add(Chord.major(root));
            all.add(Chord.minor(root));
        }
        return List.copyOf(all);
    }

    /** How many notes these two scales have in common. */
    static int sharedNotes(Scale one, Scale other) {
        // TODO step 2
        return 0;
    }

    /** The major and minor chords that you find in both scales. */
    static List<Chord> sharedChords(Scale one, Scale other) {
        // TODO step 3
        return List.of();
    }

    /** Does this scale have all notes of the chord? */
    static boolean isIn(Chord chord, Scale scale) {
        return chord.notes().stream().allMatch(note -> scale.notes().stream().anyMatch(note::soundsLike));
    }

    /** The chords that have exactly two notes in common with this one. */
    static List<Chord> neighbors(Chord chord) {
        // TODO step 4
        return List.of();
    }

    /** The shortest walk from one chord to another, over neighbors. The first and the last chord are in it too. */
    static List<Chord> walk(Chord from, Chord to) {
        // TODO step 5
        return List.of();
    }
}
