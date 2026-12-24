package jquanta.music.exercises.level2;

import static jquanta.music.PitchClass.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;
import jquanta.music.visuals.TonnetzAnimation;

/** Solution of the exercise in exercises/docs/level-2/2_eulers_map/eulers_map.md. */
public class EulersMap {

    /** The 12 keys of the piano, each with one name. */
    static final List<PitchClass> KEYS = List.of(C, C_SHARP, D, E_FLAT, E, F, F_SHARP, G, A_FLAT, A, B_FLAT, B);

    /** All 24 major and minor chords. */
    static final List<Chord> CHORDS = allChords();

    public static void main(String[] args) {
        Scale home = Scale.major(C);
        for (PitchClass key : KEYS) {
            Scale other = Scale.major(key);
            System.out.println(other + ": " + sharedNotes(home, other) + " notes, and the chords "
                    + sharedChords(home, other));
        }

        // Am is in both keys, so it is a bridge
        Scale g = Scale.major(G);
        ChordAnimation bridge = new ChordAnimation("Over the bridge", home, 90);
        bridge.add(3, Progression.of(home, "I IV vi"));
        bridge.add(3, Progression.of(g, "V7 I"));
        bridge.show();

        System.out.println("The neighbors of C: " + neighbors(Chord.major(C)));
        List<Chord> walk = walk(Chord.major(C), Chord.major(F_SHARP));
        System.out.println("From C to F♯: " + walk);

        TonnetzAnimation map = new TonnetzAnimation("A walk over Euler's map", 80);
        map.setInstrument(Instrument.STRINGS);
        for (Chord chord : walk) {
            map.add(3, chord);
        }
        // Now you are there. The V7 of the new key makes it feel like home
        map.add(3, new Chord(C_SHARP, ChordQuality.DOMINANT_SEVENTH));
        map.add(6, Chord.major(F_SHARP));
        map.show();

        int longest = 0;
        for (Chord chord : CHORDS) {
            longest = Math.max(longest, walk(Chord.major(C), chord).size() - 1);
        }
        System.out.println("From C, every chord is at most " + longest + " steps away");
        System.out.println("The big round: " + bigRound());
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
        return (int) one.notes().stream().filter(note -> other.notes().stream().anyMatch(note::soundsLike)).count();
    }

    /** The major and minor chords that you find in both scales. */
    static List<Chord> sharedChords(Scale one, Scale other) {
        return CHORDS.stream().filter(chord -> isIn(chord, one) && isIn(chord, other)).toList();
    }

    /** Does this scale have all notes of the chord? */
    static boolean isIn(Chord chord, Scale scale) {
        return chord.notes().stream().allMatch(note -> scale.notes().stream().anyMatch(note::soundsLike));
    }

    /** The chords that have exactly two notes in common with this one. */
    static List<Chord> neighbors(Chord chord) {
        return CHORDS.stream()
                .filter(other -> chord.notes().stream().filter(other::hasSoundOf).count() == 2)
                .toList();
    }

    /**
     * The shortest walk from one chord to another, over neighbors. It looks at everything that is one step away first, then at
     * everything that is two steps away, and so on.
     */
    static List<Chord> walk(Chord from, Chord to) {
        Map<Chord, Chord> cameFrom = new HashMap<>();
        cameFrom.put(from, from);
        Queue<Chord> next = new ArrayDeque<>(List.of(from));
        while (!cameFrom.containsKey(to)) {
            Chord now = next.remove();
            for (Chord neighbor : neighbors(now)) {
                if (!cameFrom.containsKey(neighbor)) {
                    cameFrom.put(neighbor, now);
                    next.add(neighbor);
                }
            }
        }
        List<Chord> walk = new ArrayList<>(List.of(to));
        while (!walk.getLast().equals(from)) {
            walk.add(cameFrom.get(walk.getLast()));
        }
        Collections.reverse(walk);
        return walk;
    }

    /** From C, two steps that you take again and again: a third down, minor and then major. It stops when it is back. */
    static List<Chord> bigRound() {
        List<Chord> round = new ArrayList<>();
        int root = 0;
        do {
            round.add(Chord.major(KEYS.get(root)));
            root = Math.floorMod(root - 3, KEYS.size());
            round.add(Chord.minor(KEYS.get(root)));
            root = Math.floorMod(root - 4, KEYS.size());
        } while (root != 0);
        return round;
    }
}
