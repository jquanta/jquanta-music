package jquanta.music.exercises.level1;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WhisperToStormTest {

    private static final List<Voice> VOICES = WhisperToStorm.ALLEGRETTO.voices();

    /** Step 1: long, short, short, long, long. That is 4 beats, and a 0 is a rest. */
    @Test
    public void testTheRhythm() {
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 76);
        WhisperToStorm.addRhythm(sound, 4, new int[] {50, 51, 52, 53, 0}, 12);
        assertEquals(List.of(), sound.notesAt(3.9));
        assertEquals(List.of(62), sound.notesAt(4.9));
        assertEquals(List.of(63), sound.notesAt(5.4));
        assertEquals(List.of(64), sound.notesAt(5.9));
        assertEquals(List.of(65), sound.notesAt(6.9));
        assertEquals(List.of(), sound.notesAt(7.1));
        assertEquals(4, Arrays.stream(WhisperToStorm.BEATS).sum(), 1e-9);
    }

    /** Step 2: 38 notes on only six keys. The first 12 are the same key. The tune is 16 bars long. */
    @Test
    public void testTheTune() {
        int[] keys = Arrays.stream(WhisperToStorm.TUNE).flatMapToInt(Arrays::stream).toArray();
        assertEquals(38, Arrays.stream(keys).filter(key -> key != 0).count());
        assertArrayEquals(new int[] {52, 54, 55, 56, 57, 59}, Arrays.stream(keys).filter(key -> key != 0).distinct().sorted().toArray());
        assertEquals(12, IntStream.range(0, keys.length).filter(i -> keys[i] != 52).findFirst().orElseThrow());
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 76);
        WhisperToStorm.addTune(sound, 0, 0);
        assertEquals(31, sound.beats(), 1e-9, "the last beat of the 32 is a rest");
    }

    /** Step 3: Beethoven goes up one octave in each round too. In bars 81, 82, 89 and 90, the highest octave is missing. */
    @Test
    public void testTheTuneInTheOrchestra() {
        assertEquals(List.of(), differences(4, 0, 0), "viola");
        assertEquals(List.of(), differences(3, 1, 12), "violin 2");
        assertEquals(List.of(), differences(2, 2, 24), "violin 1");
        assertEquals(List.of(), differences(1, 3, 12), "low winds");
        assertEquals(List.of(81, 82, 89, 90), differences(0, 3, 36), "high winds");
        assertEquals(List.of(52, 64, 76, 88), WhisperToStorm.fourRounds().notesAt(96.1));
        SimpleSound storm = new SimpleSound(Instrument.STRINGS, 76);
        WhisperToStorm.addVoice(storm, VOICES.get(0));
        WhisperToStorm.addVoice(storm, VOICES.get(1));
        assertEquals(List.of(52, 64, 76, 88), storm.notesAt(2 * 72 + 0.1));
    }

    /** The bars in which the highest note of this voice is not the tune. Every round is 16 bars, and then the last 8 again. */
    private static List<Integer> differences(int voice, int round, int higher) {
        SimpleSound tune = new SimpleSound(Instrument.STRINGS, 76);
        WhisperToStorm.addTune(tune, 48 * round, higher);
        for (int i = 4; i < 8; i++) {
            WhisperToStorm.addRhythm(tune, 48 * round + 16 + 4 * i, WhisperToStorm.TUNE[i], higher);
        }
        SimpleSound real = new SimpleSound(Instrument.STRINGS, 76);
        WhisperToStorm.addVoice(real, VOICES.get(voice));
        return IntStream.rangeClosed(24 * round + 1, 24 * round + 24).filter(bar -> IntStream.range(0, 4).anyMatch(half -> {
            double beat = 2 * (bar - 1) + half * 0.5 + 0.1;
            List<Integer> played = real.notesAt(beat);
            return !tune.notesAt(beat).equals(played.isEmpty() ? played : List.of(played.getLast()));
        })).boxed().toList();
    }

    /** Step 4: the picture with one row for each voice. */
    @Test
    public void testWhoPlaysWhen() {
        assertEquals("""
                ........####  High winds
                ........####  Low winds
                ......######  Violin 1
                ...#########  Violin 2
                ############  Viola
                ############  Cello 1
                ############  Cello 2""", rows(WhisperToStorm::row));
        assertEquals(96, WhisperToStorm.ALLEGRETTO.bars());
        assertEquals(152, WhisperToStorm.ALLEGRETTO.beats() * 60 / 76, 0.5, "about two and a half minutes");
    }

    /** Step 4: 3.5 times as many notes in the storm. */
    @Test
    public void testHowManyNotes() {
        assertArrayEquals(new int[] {64, 60, 60, 77, 81, 71, 104, 106, 138, 221, 223, 212},
                IntStream.range(0, 12).map(WhisperToStorm::countAll).toArray());
        assertEquals(3.5, 221 / 64.0, 0.05);
        assertEquals(1417, VOICES.stream().flatMap(voice -> voice.notes().stream()).mapToInt(n -> n.notes().size()).sum());
        assertEquals(83, highest(2));
        assertEquals(93, highest(3));
    }

    /** The highest key in this round. The first round is 0. */
    private static int highest(int round) {
        return VOICES.stream().flatMap(voice -> voice.notes().stream()).filter(n -> (int) (n.start() / 48) == round)
                .flatMap(n -> n.notes().stream()).mapToInt(note -> note.midi()).max().orElseThrow();
    }

    /** Step 5: our line, and what Beethoven wrote. */
    @Test
    public void testHowLoud() {
        assertEquals(33, WhisperToStorm.loudness(1));
        assertEquals(72, WhisperToStorm.loudness(37));
        assertEquals(110, WhisperToStorm.loudness(72));
        assertEquals(112, WhisperToStorm.loudness(73));
        assertEquals(112, WhisperToStorm.loudness(96));
        assertEquals(List.of(49, 33, 49, 33, 49, 96, 112, 112, 49),
                IntStream.of(1, 17, 25, 41, 49, 65, 73, 89, 96).map(WhisperToStorm::beethoven).boxed().toList());
        assertTrue(IntStream.rangeClosed(1, 48).allMatch(bar -> WhisperToStorm.beethoven(bar) <= 49), "soft for half of the time");
    }

    /** Step 5: the 8 bars that Beethoven wants softer are the same as the 8 bars before them. */
    @Test
    public void testTheEcho() {
        for (int voice : new int[] {3, 4, 5, 6}) {
            for (int part : new int[] {1, 4}) {
                List<TimedNotes> once = part(voice, part);
                List<TimedNotes> again = part(voice, part + 1);
                // In bar 40, the viola and cello 1 go on to the next bar. In bar 48, they stop
                int same = part == 4 && (voice == 4 || voice == 5) ? 13 : once.size();
                for (int i = 0; i < same; i++) {
                    assertEquals(once.get(i).notes(), again.get(i).notes());
                }
            }
        }
    }

    private static List<TimedNotes> part(int voice, int part) {
        return VOICES.get(voice).notes().stream().filter(n -> (int) (n.start() / 16) == part).toList();
    }

    /** Step 6: four chords, and one more voice in every round. */
    @Test
    public void testOurOwnStorm() {
        SimpleSound sound = WhisperToStorm.ownStorm();
        assertEquals(80, sound.beats(), 1e-9);
        assertEquals(List.of(45), sound.notesAt(0.1));
        assertEquals(List.of(45, 60, 64, 69, 76), sound.notesAt(64.1));
    }

    /** Extra challenge: the rhythm goes up from voice to voice. */
    @Test
    public void testWhoHasTheRhythm() {
        assertEquals("""
                ........#TTT  High winds
                ........#TTT  Low winds
                ......TTT###  Violin 1
                ...TTT######  Violin 2
                TTT#########  Viola
                TTT#########  Cello 1
                TTT#########  Cello 2""", rows(WhisperToStorm::rhythmRow));
    }

    /** Extra challenge: in bar 73, one voice plays halves of a beat, and others play thirds of a beat. */
    @Test
    public void testTwoAgainstThree() {
        assertEquals(List.of(144.5, 145.0, 145.5), starts(3));
        assertEquals(3, starts(5).stream().filter(start -> start < 145).count());
        assertEquals(144 + 1 / 3.0, starts(5).get(1), 1e-9);
    }

    private static List<Double> starts(int voice) {
        return VOICES.get(voice).notes().stream().filter(n -> !n.isRest() && n.start() >= 144 && n.start() < 146)
                .map(TimedNotes::start).toList();
    }

    private static String rows(Function<Voice, String> row) {
        return VOICES.stream().map(voice -> row.apply(voice) + "  " + voice.name()).collect(Collectors.joining("\n"));
    }

    /** The picture of four bars on paper: 8 beats, for all voices. */
    @Test
    public void testTheSheetMusic() {
        assertEquals(8, WhisperToStorm.sheet().beats(), 1e-9);
    }
}
