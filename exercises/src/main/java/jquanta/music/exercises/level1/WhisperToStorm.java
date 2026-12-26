package jquanta.music.exercises.level1;

import java.awt.Color;

import jquanta.common.charts.SimpleChart;
import jquanta.common.sound.Clef;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.Loudness;
import jquanta.common.sound.SheetMusic;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.pieces.LoudnessChange;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import jquanta.music.visuals.PieceSheet;
import jquanta.music.visuals.PieceSound;

/** Solution of the exercise in exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md. */
public class WhisperToStorm {

    /** How long the five notes of the rhythm last, in beats. */
    static final double[] BEATS = {1, 0.5, 0.5, 1, 1};

    /** The tune: eight times five keys. A 0 is a rest. */
    static final int[][] TUNE = {
            {52, 52, 52, 52, 52}, {52, 52, 52, 52, 52}, {52, 52, 54, 55, 55}, {55, 55, 55, 55, 0},
            {55, 55, 57, 59, 59}, {54, 54, 56, 57, 57}, {52, 52, 52, 52, 52}, {52, 54, 56, 57, 0}
    };

    /** What the whole orchestra plays: 96 bars of 2 beats, for seven voices. */
    static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    private static final Color TUNE_COLOR = new Color(0xC2571A);

    public static void main(String[] args) {
        // Step 1: one rhythm, on one key
        SimpleSound rhythm = new SimpleSound(Instrument.STRINGS, 76);
        for (int i = 0; i < 4; i++) {
            addRhythm(rhythm, 4 * i, new int[] {52, 52, 52, 52, 52}, 0);
        }
        rhythm.play();

        // Step 2: the tune
        SimpleSound tune = new SimpleSound(Instrument.STRINGS, 76);
        addTune(tune, 0, 0);
        tune.play();

        // Step 3: four rounds, each one an octave higher
        fourRounds().play();

        // Step 4: the whole orchestra. Who plays when, and how many notes?
        for (Voice voice : ALLEGRETTO.voices()) {
            System.out.println(row(voice) + "  " + voice.name());
        }
        notesChart().show();

        // Step 5: from a whisper to a storm
        orchestra().play();
        loudnessChart().show();
        PieceSound.of(ALLEGRETTO, Instrument.STRINGS).play();
        PieceSheet.of(ALLEGRETTO).show();

        // Step 6: our own storm
        ownStorm().play();
    }

    /** Adds five notes with the rhythm long, short, short, long, long. They sound this many keys higher. A 0 is a rest. */
    static void addRhythm(SimpleSound sound, double start, int[] keys, int higher) {
        double beat = start;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != 0) {
                sound.addAt(beat, BEATS[i], keys[i] + higher);
            }
            beat += BEATS[i];
        }
    }

    /** Adds the whole tune, so 32 beats. It sounds this many keys higher. */
    static void addTune(SimpleSound sound, double start, int higher) {
        for (int i = 0; i < TUNE.length; i++) {
            addRhythm(sound, start + 4 * i, TUNE[i], higher);
        }
    }

    /** The tune four times. Each round is an octave higher, and in the last one, four octaves sound together. */
    static SimpleSound fourRounds() {
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 76);
        addTune(sound, 0, 0);
        addTune(sound, 32, 12);
        addTune(sound, 64, 24);
        for (int higher = 0; higher <= 36; higher += 12) {
            addTune(sound, 96, higher);
        }
        return sound;
    }

    /** Adds everything that one voice of the orchestra plays. */
    static void addVoice(SimpleSound sound, Voice voice) {
        for (TimedNotes moment : voice.notes()) {
            if (!moment.isRest()) {
                int bar = (int) (moment.start() / 2) + 1;
                sound.setLoudness(loudness(bar));
                sound.addAt(moment.start(), moment.beats(), Note.midi(moment.notes()));
            }
        }
    }

    /** The whole orchestra, as loud as we want it. */
    static SimpleSound orchestra() {
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 76);
        for (Voice voice : ALLEGRETTO.voices()) {
            addVoice(sound, voice);
        }
        return sound;
    }

    /** How many notes does this voice start in this part of 8 bars? The first part is 0. Three notes together are three. */
    static int count(Voice voice, int part) {
        int count = 0;
        for (TimedNotes moment : voice.notes()) {
            if (!moment.isRest() && (int) (moment.start() / 16) == part) {
                count += moment.notes().size();
            }
        }
        return count;
    }

    /** One sign for every 8 bars: # if this voice plays, and a dot if it is silent. */
    static String row(Voice voice) {
        String row = "";
        for (int part = 0; part < 12; part++) {
            row += count(voice, part) > 0 ? "#" : ".";
        }
        return row;
    }

    /** How many notes do all voices together start in this part of 8 bars? */
    static int countAll(int part) {
        int count = 0;
        for (Voice voice : ALLEGRETTO.voices()) {
            count += count(voice, part);
        }
        return count;
    }

    static SimpleChart notesChart() {
        SimpleChart chart = new SimpleChart("More and more notes");
        chart.setXAxis("The first of 8 bars");
        chart.setYAxis("Notes in these 8 bars");
        for (int part = 0; part < 12; part++) {
            chart.addPoint("All voices together", 8 * part + 1, countAll(part));
        }
        return chart;
    }

    /** How loud the notes in this bar are: from 33 in bar 1 to 112 in bar 73, along a straight line. After that, it stays loud. */
    static int loudness(int bar) {
        if (bar >= 73) {
            return 112;
        }
        return 33 + (112 - 33) * (bar - 1) / 72;
    }

    /** Our straight line, next to what Beethoven wrote. He goes back to a whisper twice, before the storm. */
    static SimpleChart loudnessChart() {
        SimpleChart chart = new SimpleChart("How loud is it?");
        chart.setXAxis("Bar");
        chart.setYAxis("Loudness");
        for (int bar = 1; bar <= ALLEGRETTO.bars(); bar++) {
            chart.addPoint("Our line", bar, loudness(bar));
            chart.addPoint("Beethoven", bar, beethoven(bar));
        }
        return chart;
    }

    /** How loud Beethoven wants the tune at the start of this bar. */
    static int beethoven(int bar) {
        // The viola, violin 2, violin 1 and the high wind instruments have the tune, 24 bars each
        int[] who = {4, 3, 2, 0};
        Voice voice = ALLEGRETTO.voices().get(who[(bar - 1) / 24]);
        double beat = 2 * (bar - 1);
        double now = 80;
        for (LoudnessChange change : voice.loudness()) {
            if (change.start() <= beat) {
                double part = change.beats() == 0 ? 1 : Math.min(1, (beat - change.start()) / change.beats());
                now += part * (Loudness.of(change.to()).number() - now);
            }
        }
        return (int) Math.round(now);
    }

    /** Bars 71 to 74 on paper: the storm begins in bar 73. The tune is orange. */
    static SheetMusic sheet() {
        double from = 2 * 70;
        double to = from + 8;
        SheetMusic sheet = new SheetMusic("Allegretto, bars 71 to 74", 76);
        sheet.setTime(2, 4);
        sheet.setKey("Am");
        sheet.noEndLine();
        for (Voice voice : ALLEGRETTO.voices()) {
            SheetMusic.Staff staff = sheet.addStaff(voice.name(), Clef.valueOf(voice.clef().toUpperCase()));
            for (TimedNotes moment : voice.notes()) {
                if (moment.start() < from || moment.start() >= to) {
                    continue;
                }
                double start = moment.start() - from;
                if (moment.isRest()) {
                    staff.addRest(moment.beats());
                } else {
                    staff.addAt(start, moment.beats(), moment.notes().stream().map(Note::toString).toArray(String[]::new));
                }
            }
            // First, violin 1 has the tune, and then the wind instruments
            if (voice.name().equals("Violin 1")) {
                staff.setColor(0, 4, TUNE_COLOR);
            } else if (voice.name().endsWith("winds")) {
                staff.setColor(4, 4, TUNE_COLOR);
            }
            staff.setLoudnessAt(4, Loudness.VERY_LOUD);
        }
        return sheet;
    }

    /** Our own storm: one rhythm on the chords Am, F, C and G. In every round, one more voice joins, and it gets louder. */
    static SimpleSound ownStorm() {
        int[][] chords = {{45, 60, 64, 69, 76}, {41, 60, 65, 69, 77}, {48, 60, 64, 72, 79}, {43, 59, 62, 71, 79}};
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 100);
        for (int round = 0; round < 5; round++) {
            sound.setLoudness(33 + round * 20);
            for (int c = 0; c < chords.length; c++) {
                for (int voice = 0; voice <= round; voice++) {
                    int key = chords[c][voice];
                    addRhythm(sound, 16 * round + 4 * c, new int[] {key, key, key, key, key}, 0);
                }
            }
        }
        return sound;
    }

    /** Extra challenge: T if this voice begins these 8 bars with the rhythm of the tune, and # if it plays something else. */
    static String rhythmRow(Voice voice) {
        String row = "";
        for (int part = 0; part < 12; part++) {
            row += hasRhythm(voice, 16 * part) ? "T" : count(voice, part) > 0 ? "#" : ".";
        }
        return row;
    }

    /** Does this voice play long, short, short, long, long from this beat? */
    static boolean hasRhythm(Voice voice, double start) {
        double beat = start;
        for (double beats : BEATS) {
            boolean found = false;
            for (TimedNotes moment : voice.notes()) {
                if (moment.start() == beat && moment.beats() == beats && !moment.isRest()) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
            beat += beats;
        }
        return true;
    }
}
