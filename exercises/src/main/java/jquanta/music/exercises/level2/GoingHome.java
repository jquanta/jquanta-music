package jquanta.music.exercises.level2;

import static jquanta.music.PitchClass.*;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** Solution of the exercise in exercises/docs/level-2/1_going_home/going_home.md. */
public class GoingHome {

    static final Scale KEY = Scale.major(C);
    static final Chord HOME = Chord.major(C);
    static final Chord G7 = new Chord(G, ChordQuality.DOMINANT_SEVENTH);

    static final int KEYS_IN_AN_OCTAVE = 12;

    /** A chord, and the four notes that play it. */
    record Part(Chord chord, List<Note> notes) { }

    static final Part START = new Part(HOME, notes(C, 3, E, 4, G, 4, C, 5));
    static final Part A_MINOR = new Part(Chord.minor(A), notes(A, 2, E, 4, A, 4, C, 5));
    static final Part F_MAJOR = new Part(Chord.major(F), notes(F, 2, F, 4, A, 4, C, 5));
    static final Part G_SEVENTH = new Part(G7, notes(G, 2, D, 4, F, 4, B, 4));
    static final Part END = new Part(HOME, notes(C, 3, C, 4, E, 4, C, 5));

    public static void main(String[] args) {
        // It stops one chord too early
        SimpleSound open = new SimpleSound(Instrument.PIANO, 80);
        for (Part part : List.of(START, F_MAJOR, G_SEVENTH)) {
            open.add(2, Note.midi(part.notes()));
        }
        open.play();

        for (PitchClass note : G7.notes()) {
            System.out.println(note + " is " + distanceToHome(note) + " from a note of C");
        }
        for (Chord chord : KEY.chords()) {
            System.out.println(chord + " has a pull of " + pull(chord));
        }
        System.out.println(G7 + " has a pull of " + pull(G7));

        ChordAnimation music = new ChordAnimation("Going home", KEY, 80);
        for (Part part : List.of(START, A_MINOR, F_MAJOR, G_SEVENTH, END)) {
            music.add(4, part.chord(), part.notes());
        }
        // The same, but the last chord is a surprise
        for (Part part : List.of(START, F_MAJOR, G_SEVENTH, A_MINOR)) {
            music.add(4, part.chord(), part.notes());
        }
        music.setTension(GoingHome::pull);
        music.show();

        for (PitchClass root : List.of(C, D_FLAT, D, E_FLAT, E, F, G_FLAT, G, A_FLAT, A, B_FLAT, B)) {
            Chord seventh = new Chord(root, ChordQuality.DOMINANT_SEVENTH);
            if (seventh.hasSoundOf(F) && seventh.hasSoundOf(B)) {
                System.out.println(seventh + " has both F and B, and a pull of " + pull(seventh));
            }
        }
        Chord e7 = new Chord(E, ChordQuality.DOMINANT_SEVENTH);
        System.out.println(e7 + " has a pull of " + pull(e7, Chord.minor(A)) + " to Am");
    }

    private static List<Note> notes(PitchClass a, int octaveA, PitchClass b, int octaveB, PitchClass c, int octaveC,
            PitchClass d, int octaveD) {
        return List.of(a.inOctave(octaveA), b.inOctave(octaveB), c.inOctave(octaveC), d.inOctave(octaveD));
    }

    /** How many keys you go from one note to the other, up or down, whichever is shorter. */
    static int distance(PitchClass one, PitchClass other) {
        int up = Math.floorMod(other.semitonesAboveC() - one.semitonesAboveC(), KEYS_IN_AN_OCTAVE);
        return Math.min(up, KEYS_IN_AN_OCTAVE - up);
    }

    /** How many keys this note is from the closest note of the chord C. */
    static int distanceToHome(PitchClass note) {
        return distanceTo(HOME, note);
    }

    private static int distanceTo(Chord home, PitchClass note) {
        return home.notes().stream().mapToInt(other -> distance(note, other)).min().orElseThrow();
    }

    /** Are there two notes that are 6 keys apart? */
    static boolean hasTritone(Chord chord) {
        for (PitchClass one : chord.notes()) {
            for (PitchClass other : chord.notes()) {
                if (distance(one, other) == 6) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Our own model: a point for every note that is one key from home, and a point for two notes that are 6 keys apart. */
    static int pull(Chord chord) {
        return pull(chord, HOME);
    }

    /** The same, if another chord is home. */
    static int pull(Chord chord, Chord home) {
        int almostHome = (int) chord.notes().stream().filter(note -> distanceTo(home, note) == 1).count();
        return almostHome + (hasTritone(chord) ? 1 : 0);
    }
}
