package jquanta.music.exercises.level2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import jquanta.music.visuals.PieceSheet;
import jquanta.music.visuals.PieceSound;

/** Solution of the exercise in exercises/docs/level-2/5_four_notes/four_notes.md. */
public class FourNotes {

    /** The first 21 bars. Every bar has 2 beats. */
    static final Piece OPENING = Pieces.get("classical/beethoven/symphony_5_opening");

    public static void main(String[] args) {
        // Step 1: the first five bars
        SimpleSound start = new SimpleSound(Instrument.STRINGS, OPENING.beatsPerMinute());
        addMotif(start, 0, 67, 63, 4);
        addMotif(start, 6, 65, 62, 6);
        start.play();

        // Step 2: violin 1 alone, and then everybody
        SimpleSound alone = new SimpleSound(Instrument.STRINGS, OPENING.beatsPerMinute());
        addVoice(alone, OPENING.voices().getFirst());
        alone.play();
        PieceSound.of(OPENING, Instrument.STRINGS).play();
        PieceSheet.of(OPENING).show();

        // Steps 3 and 4: find the motif, and count
        int motifs = 0;
        int notes = 0;
        for (Voice voice : OPENING.voices()) {
            System.out.println(voice.name() + ": " + countMotifs(voice) + " motifs in " + countNotes(voice) + " notes");
            motifs += countMotifs(voice);
            notes += countNotes(voice);
        }
        System.out.println(4 * motifs + " of the " + notes + " notes are in a motif");

        // Step 5: who plays it, and when?
        for (Voice voice : OPENING.voices()) {
            System.out.println(row(voice) + "  " + voice.name());
        }
        chart().show();

        // Step 6: our own piece
        ownPiece().play();
    }

    /** Adds three short notes and a long one. The first note starts half a beat after this beat. */
    static void addMotif(SimpleSound sound, double beat, int shortKey, int longKey, double longBeats) {
        for (int i = 1; i <= 3; i++) {
            sound.addAt(beat + i * 0.5, 0.5, shortKey);
        }
        sound.addAt(beat + 2, longBeats, longKey);
    }

    /** Adds everything that one voice plays. */
    static void addVoice(SimpleSound sound, Voice voice) {
        for (TimedNotes moment : voice.notes()) {
            if (!moment.isRest()) {
                sound.addAt(moment.start(), moment.beats(), Note.midi(moment.notes()));
            }
        }
    }

    /** Does a motif start at place i in this list: short, short, short, long? */
    static boolean isMotif(List<TimedNotes> notes, int i) {
        if (i + 3 >= notes.size()) {
            return false;
        }
        for (int j = i; j < i + 3; j++) {
            if (notes.get(j).isRest() || notes.get(j).beats() != 0.5) {
                return false;
            }
        }
        TimedNotes last = notes.get(i + 3);
        return !last.isRest() && last.beats() >= 1;
    }

    /** How often does this voice play the motif? */
    static int countMotifs(Voice voice) {
        int count = 0;
        for (int i = 0; i < voice.notes().size(); i++) {
            if (isMotif(voice.notes(), i)) {
                count++;
            }
        }
        return count;
    }

    /** How often does this voice play something? A chord counts once, and a rest doesn't count. */
    static int countNotes(Voice voice) {
        int count = 0;
        for (TimedNotes moment : voice.notes()) {
            if (!moment.isRest()) {
                count++;
            }
        }
        return count;
    }

    /** One sign for every bar: # if this voice starts a motif in that bar, and a dot if not. */
    static String row(Voice voice) {
        char[] row = ".".repeat(OPENING.bars()).toCharArray();
        for (int i = 0; i < voice.notes().size(); i++) {
            if (isMotif(voice.notes(), i)) {
                row[(int) (voice.notes().get(i).start() / 2)] = '#';
            }
        }
        return new String(row);
    }

    /** How many motifs have started since the first bar? */
    static SimpleChart chart() {
        SimpleChart chart = new SimpleChart("How many motifs so far?");
        chart.setXAxis("Bar");
        chart.setYAxis("Motifs since the start");
        int[] together = new int[OPENING.bars()];
        for (Voice voice : OPENING.voices()) {
            String row = row(voice);
            int count = 0;
            for (int bar = 1; bar <= row.length(); bar++) {
                if (row.charAt(bar - 1) == '#') {
                    count++;
                }
                together[bar - 1] += count;
                chart.addPoint(voice.name(), bar, count);
            }
        }
        for (int bar = 1; bar <= together.length; bar++) {
            chart.addPoint("Together", bar, together[bar - 1]);
        }
        return chart;
    }

    /** A piece of our own: one motif in every bar, on the notes of the chords Am, Dm, E and Am. */
    static SimpleSound ownPiece() {
        int[][] keys = {{57, 52}, {64, 60}, {69, 64}, {65, 62}, {69, 65}, {74, 69},
                {71, 68}, {76, 71}, {80, 76}, {81, 69}};
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 200);
        for (int bar = 0; bar < keys.length; bar++) {
            addMotif(sound, 2 * bar, keys[bar][0], keys[bar][1], bar == keys.length - 1 ? 6 : 4);
        }
        return sound;
    }

    /** Extra challenge: are the three short notes the same key? */
    static boolean isSameKey(List<TimedNotes> notes, int i) {
        return notes.get(i).notes().equals(notes.get(i + 1).notes()) && notes.get(i).notes().equals(notes.get(i + 2).notes());
    }

    /** Extra challenge: how many motifs are left, if every voice plays the same notes and rests in an order by chance? */
    static int shuffled(Random random) {
        int count = 0;
        for (Voice voice : OPENING.voices()) {
            List<TimedNotes> notes = new ArrayList<>(voice.notes());
            Collections.shuffle(notes, random);
            count += countMotifs(new Voice(voice.name(), notes));
        }
        return count;
    }
}
