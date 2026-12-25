package jquanta.music.exercises.level1;

import java.awt.Color;
import java.util.Arrays;
import java.util.Random;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Clef;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SheetMusic;
import jquanta.common.sound.SimpleSound;

/** Solution of the exercise in exercises/docs/level-1/3_three_violins/three_violins.md. */
public class ThreeViolins {

    static final int BEATS_PER_MINUTE = 60;

    /** The low notes. They last one beat each, and then they start again. */
    static final int[] BASS = {50, 45, 47, 42, 43, 38, 43, 45};

    /** The start of the melody: four parts of 8 beats. In the last two parts, the notes are twice as fast. */
    static final int[][] MELODY = {
            {78, 76, 74, 73, 71, 69, 71, 73},
            {74, 73, 71, 69, 67, 66, 67, 64},
            {62, 66, 69, 67, 66, 62, 66, 64, 62, 59, 62, 69, 67, 71, 69, 67},
            {66, 62, 64, 73, 74, 78, 81, 69, 71, 67, 69, 66, 62, 74, 74, 73}
    };

    /** The chord that belongs to each note of the bass: D, A, Bm, F♯m, G, D, G and A. */
    static final int[][] CHORDS = {
            {62, 66, 69}, {57, 61, 64}, {59, 62, 66}, {54, 57, 61},
            {55, 59, 62}, {62, 66, 69}, {55, 59, 62}, {57, 61, 64}
    };

    /** On paper, every part of the melody has its own color. */
    private static final Color[] COLORS = {
            new Color(0xC97A00), new Color(0x2F6FB5), new Color(0x3F8A2E), new Color(0xB8431F)
    };

    public static void main(String[] args) {
        // Three violins, each one 8 beats after the one before it
        canon(8).play();
        sheet().show();

        for (int part = 0; part < MELODY.length; part++) {
            System.out.println("Part " + (part + 1) + ": " + howManyFit(MELODY[part], 0) + " of "
                    + MELODY[part].length + " notes fit");
        }

        // The same, but each violin is only 1 beat after the one before it
        canon(1).play();

        SimpleChart chart = new SimpleChart("When may the violin start?");
        chart.setXAxis("Beats after the bass");
        chart.setYAxis("Notes that fit, of 48");
        for (int late = 0; late <= 16; late++) {
            System.out.println(late + " beats late: " + howManyFit(late) + " notes fit");
            chart.addPoint("Notes that fit", late, howManyFit(late));
        }
        chart.show();

        // Your own part, together with the first part of Pachelbel
        int[] own = ownPart(new Random());
        System.out.println("Our own part: " + Arrays.toString(own));
        SimpleSound duet = new SimpleSound(Instrument.STRINGS, BEATS_PER_MINUTE);
        addBass(duet, 2);
        addPart(duet, 0, own);
        addPart(duet, 8, own);
        addPart(duet, 8, MELODY[0]);
        duet.play();
    }

    /** The bass, and three violins. Each voice starts this many beats after the one before it. */
    static SimpleSound canon(int late) {
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, BEATS_PER_MINUTE);
        double end = 3 * late + 8 * MELODY.length;
        addBass(sound, (int) Math.ceil(end / 8));
        for (int violin = 1; violin <= 3; violin++) {
            addViolin(sound, violin * late);
        }
        return sound;
    }

    /** The first 10 bars as sheet music. Then the first violin is ready with its four parts. */
    static SheetMusic sheet() {
        SheetMusic sheet = new SheetMusic("Pachelbel's Canon, the start", BEATS_PER_MINUTE);
        sheet.setKey("D");
        for (int violin = 1; violin <= 3; violin++) {
            SheetMusic.Staff staff = sheet.addStaff("Violin " + violin, Clef.TREBLE);
            staff.addRest(8 * violin);
            for (int part = 0; part <= 4 - violin; part++) {
                staff.setColor(staff.beats(), 8, COLORS[part]);
                for (int key : MELODY[part]) {
                    staff.add(8.0 / MELODY[part].length, key);
                }
            }
        }
        SheetMusic.Staff bass = sheet.addStaff("Bass", Clef.BASS);
        for (int i = 0; i < 5 * BASS.length; i++) {
            bass.add(1, BASS[i % BASS.length]);
        }
        // The canon goes on after this
        sheet.noEndLine();
        return sheet;
    }

    /** Adds the eight low notes, this many times. */
    static void addBass(SimpleSound sound, int times) {
        for (int i = 0; i < times * BASS.length; i++) {
            sound.addAt(i, 1, BASS[i % BASS.length]);
        }
    }

    /** Adds one violin, that starts at this beat and plays the whole melody. */
    static void addViolin(SimpleSound sound, double start) {
        for (int part = 0; part < MELODY.length; part++) {
            addPart(sound, start + 8 * part, MELODY[part]);
        }
    }

    /** Adds one part of the melody. It always lasts 8 beats, so 16 notes are twice as fast as 8 notes. */
    static void addPart(SimpleSound sound, double start, int[] part) {
        double beats = 8.0 / part.length;
        for (int i = 0; i < part.length; i++) {
            sound.addAt(start + i * beats, beats, part[i]);
        }
    }

    /** Is this key one of the notes of the chord? It doesn't matter in which octave. */
    static boolean fits(int key, int[] chord) {
        for (int note : chord) {
            if (note % 12 == key % 12) {
                return true;
            }
        }
        return false;
    }

    /** How many notes of one part fit, if it starts this many beats after the bass? */
    static int howManyFit(int[] part, int late) {
        double beats = 8.0 / part.length;
        int count = 0;
        for (int i = 0; i < part.length; i++) {
            int beat = (int) (late + i * beats);
            if (fits(part[i], CHORDS[beat % 8])) {
                count++;
            }
        }
        return count;
    }

    /** How many notes of the melody fit, if the violin starts this many beats after the bass? */
    static int howManyFit(int late) {
        int count = 0;
        for (int[] part : MELODY) {
            count += howManyFit(part, late);
        }
        return count;
    }

    /** A part of 8 notes, with one note of every chord, by chance. So every note fits. */
    static int[] ownPart(Random random) {
        int[] part = new int[8];
        for (int beat = 0; beat < 8; beat++) {
            part[beat] = CHORDS[beat][random.nextInt(3)];
        }
        return part;
    }

    /** Extra challenge: how many keys is one part above the other one, for each note? */
    static int[] between(int[] high, int[] low) {
        int[] keys = new int[high.length];
        for (int i = 0; i < high.length; i++) {
            keys[i] = high[i] - low[i];
        }
        return keys;
    }
}
