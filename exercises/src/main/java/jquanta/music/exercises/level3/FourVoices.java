package jquanta.music.exercises.level3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ToIntBiFunction;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

/** Solution of the exercise in exercises/docs/level-3/1_four_voices/four_voices.md. */
public class FourVoices {

    static final Scale KEY = Scale.major(PitchClass.C);
    static final Progression ROW = Progression.of(KEY, "I vi IV ii V7 I IV V7 vi ii V7 I");

    /** The notes that each voice can sing, from the lowest voice to the highest. */
    static final int[] LOWEST = {40, 48, 55, 60};
    static final int[] HIGHEST = {60, 67, 74, 79};
    static final int VOICES = 4;
    static final int OCTAVE = 12;

    /** Four notes for one chord, from the lowest voice to the highest. */
    record Voicing(int bass, int tenor, int alto, int soprano) {

        int note(int voice) {
            return switch (voice) {
                case 0 -> bass;
                case 1 -> tenor;
                case 2 -> alto;
                default -> soprano;
            };
        }
    }

    public static void main(String[] args) {
        for (Chord chord : ROW.chords().stream().distinct().toList()) {
            System.out.println(chord + ": " + voicings(chord).size() + " ways");
        }
        Voicing start = voicings(ROW.chords().getFirst()).getFirst();
        System.out.println("From " + start);
        System.out.println("Step by step: " + movement(stepByStep(ROW.chords(), start)) + " keys");
        System.out.println("The best row: " + movement(best(ROW.chords(), (i, voicing) -> i > 0 || voicing.equals(start))) + " keys");
        List<Voicing> best = best(ROW.chords(), (i, voicing) -> true);
        System.out.println("The best row from any start: " + movement(best) + " keys");
        best.forEach(System.out::println);

        // The highest voice sings this melody, and Java writes the other three
        int[] melody = {67, 69, 69, 69, 71, 72, 72, 71, 72, 69, 71, 72};
        System.out.println("With a melody: " + movement(best(ROW.chords(), (i, voicing) -> voicing.soprano() == melody[i]))
                + " keys");
        System.out.println("With any note in the bass: " + movement(freeBass(ROW.chords())) + " keys");
        System.out.println("With a nicer alto: " + movement(nicerAlto(ROW.chords(), 3)) + " keys");

        ChordAnimation music = new ChordAnimation("Four voices", KEY, 80);
        music.setInstrument(Instrument.STRINGS);
        for (int i = 0; i < best.size(); i++) {
            music.add(2, ROW.chords().get(i), notes(best.get(i), ROW.chords().get(i)));
        }
        music.show();
    }

    /** All ways to give the notes of this chord to four voices, with its root in the lowest one. */
    static List<Voicing> voicings(Chord chord) {
        return anyBass(chord).stream().filter(voicing -> voicing.bass() % OCTAVE == chord.root().semitonesAboveC()).toList();
    }

    /** All ways to give the notes of this chord to four voices, with any of its notes in the lowest one. */
    static List<Voicing> anyBass(Chord chord) {
        List<Voicing> all = new ArrayList<>();
        for (int bass : keys(chord, 0)) {
            for (int tenor : keys(chord, 1)) {
                for (int alto : keys(chord, 2)) {
                    for (int soprano : keys(chord, 3)) {
                        Voicing voicing = new Voicing(bass, tenor, alto, soprano);
                        if (isGood(voicing, chord)) {
                            all.add(voicing);
                        }
                    }
                }
            }
        }
        return all;
    }

    /** The keys that this voice can sing, and that are in the chord. */
    private static List<Integer> keys(Chord chord, int voice) {
        List<Integer> keys = new ArrayList<>();
        for (int key = LOWEST[voice]; key <= HIGHEST[voice]; key++) {
            if (has(chord, key)) {
                keys.add(key);
            }
        }
        return keys;
    }

    private static boolean has(Chord chord, int key) {
        return chord.notes().stream().anyMatch(note -> note.semitonesAboveC() == key % OCTAVE);
    }

    /** The voices don't cross, the upper three stay together, and no note of the chord is missing. */
    private static boolean isGood(Voicing voicing, Chord chord) {
        for (int voice = 1; voice < VOICES; voice++) {
            int gap = voicing.note(voice) - voicing.note(voice - 1);
            if (gap <= 0 || voice > 1 && gap > OCTAVE) {
                return false;
            }
        }
        return chord.notes().stream().allMatch(note -> has(voicing, note));
    }

    private static boolean has(Voicing voicing, PitchClass note) {
        for (int voice = 0; voice < VOICES; voice++) {
            if (voicing.note(voice) % OCTAVE == note.semitonesAboveC()) {
                return true;
            }
        }
        return false;
    }

    /** May this chord follow the other one? */
    static boolean mayFollow(Voicing from, Voicing to) {
        return !hasParallels(from, to) && leadingNoteGoesHome(from, to);
    }

    /** Do two voices that are a fifth or an octave apart, move to another fifth or octave? */
    static boolean hasParallels(Voicing from, Voicing to) {
        for (int low = 0; low < VOICES; low++) {
            for (int high = low + 1; high < VOICES; high++) {
                int before = (from.note(high) - from.note(low)) % OCTAVE;
                int after = (to.note(high) - to.note(low)) % OCTAVE;
                boolean moves = from.note(low) != to.note(low);
                if (moves && before == after && (before == 0 || before == 7)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The B is one key below C. If the next chord has a C, the voice with the B goes there. */
    static boolean leadingNoteGoesHome(Voicing from, Voicing to) {
        int leading = KEY.note(7).semitonesAboveC();
        boolean homeIsNext = has(to, KEY.tonic());
        for (int voice = 0; voice < VOICES; voice++) {
            if (homeIsNext && from.note(voice) % OCTAVE == leading && to.note(voice) != from.note(voice) + 1) {
                return false;
            }
        }
        return true;
    }

    /** How many keys the four voices move together. */
    static int movement(Voicing from, Voicing to) {
        int sum = 0;
        for (int voice = 0; voice < VOICES; voice++) {
            sum += Math.abs(to.note(voice) - from.note(voice));
        }
        return sum;
    }

    static int movement(List<Voicing> row) {
        int sum = 0;
        for (int i = 1; i < row.size(); i++) {
            sum += movement(row.get(i - 1), row.get(i));
        }
        return sum;
    }

    /** Always takes the smallest step to the next chord, and never looks further. */
    static List<Voicing> stepByStep(List<Chord> chords, Voicing start) {
        List<Voicing> row = new ArrayList<>(List.of(start));
        for (Chord chord : chords.subList(1, chords.size())) {
            Voicing now = row.getLast();
            Voicing next = null;
            for (Voicing voicing : voicings(chord)) {
                if (mayFollow(now, voicing) && (next == null || movement(now, voicing) < movement(now, next))) {
                    next = voicing;
                }
            }
            if (next == null) {
                throw new IllegalStateException("No way to go on after " + row);
            }
            row.add(next);
        }
        return row;
    }

    /** A voicing, how many keys the best row to it has moved, and the voicing before it in that row. */
    private record Place(Voicing voicing, int moved, Place before) { }

    /**
     * The row with the least movement of all. For every voicing of a chord, it keeps only the best row that ends there.
     *
     * @param allowed may this voicing play the chord with this number? The first chord has number 0
     * @throws IllegalArgumentException if no row is allowed
     */
    static List<Voicing> best(List<Chord> chords, BiPredicate<Integer, Voicing> allowed) {
        return best(chords, FourVoices::voicings, FourVoices::movement, allowed);
    }

    /** The extra challenge: the same without rule 3, so the bass can sing any note of the chord. */
    static List<Voicing> freeBass(List<Chord> chords) {
        return best(chords, FourVoices::anyBass, FourVoices::movement, (i, voicing) -> true);
    }

    /** The extra challenge: if the alto repeats its note, that costs as much as moving this number of keys. */
    static List<Voicing> nicerAlto(List<Chord> chords, int extra) {
        return best(chords, FourVoices::voicings, (from, to) -> movement(from, to) + (from.alto() == to.alto() ? extra : 0),
                (i, voicing) -> true);
    }

    private static List<Voicing> best(List<Chord> chords, Function<Chord, List<Voicing>> ways,
            ToIntBiFunction<Voicing, Voicing> cost, BiPredicate<Integer, Voicing> allowed) {
        List<Place> places = new ArrayList<>();
        for (Voicing voicing : ways.apply(chords.getFirst())) {
            if (allowed.test(0, voicing)) {
                places.add(new Place(voicing, 0, null));
            }
        }
        for (int i = 1; i < chords.size(); i++) {
            List<Place> next = new ArrayList<>();
            for (Voicing voicing : ways.apply(chords.get(i))) {
                if (!allowed.test(i, voicing)) {
                    continue;
                }
                Place best = null;
                for (Place place : places) {
                    int moved = place.moved() + cost.applyAsInt(place.voicing(), voicing);
                    if (mayFollow(place.voicing(), voicing) && (best == null || moved < best.moved())) {
                        best = new Place(voicing, moved, place);
                    }
                }
                if (best != null) {
                    next.add(best);
                }
            }
            places = next;
        }
        if (places.isEmpty()) {
            throw new IllegalArgumentException("No row follows all the rules");
        }
        Place end = Collections.min(places, (one, other) -> Integer.compare(one.moved(), other.moved()));
        List<Voicing> row = new ArrayList<>();
        for (Place place = end; place != null; place = place.before()) {
            row.add(place.voicing());
        }
        Collections.reverse(row);
        return row;
    }

    /** The same four notes, with their names, for the animation. */
    static List<Note> notes(Voicing voicing, Chord chord) {
        List<Note> notes = new ArrayList<>();
        for (int voice = 0; voice < VOICES; voice++) {
            int key = voicing.note(voice);
            for (PitchClass name : chord.notes()) {
                if (name.semitonesAboveC() == key % OCTAVE) {
                    notes.add(name.inOctave(key / OCTAVE - 1));
                }
            }
        }
        return notes;
    }
}
