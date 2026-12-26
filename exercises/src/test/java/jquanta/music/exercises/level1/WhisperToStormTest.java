package jquanta.music.exercises.level1;

import jquanta.music.pieces.Motif;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks what the page says. BuildTheStormTest checks the loudness, and how many notes there are. */
public class WhisperToStormTest {

    private static final Piece PIECE = WhisperToStorm.ALLEGRETTO;
    private static final List<Motif.Place> TUNE = Motif.tune(PIECE, "Viola", 1, 24).placesIn(PIECE);

    /** Step 2: three voices start, the others join in bars 25, 49 and 65, and nobody stops for a whole round of 8 bars. */
    @Test
    public void testWhoJoinsWhen() {
        assertEquals(List.of(65, 65, 49, 25, 1, 1, 1), PIECE.voices().stream().map(WhisperToStormTest::firstBar).toList());
        for (Voice voice : PIECE.voices()) {
            for (int part = (firstBar(voice) - 1) / 8; part < 12; part++) {
                assertTrue(count(PIECE, voice, 8 * part + 1, 8 * part + 8) > 0, voice.name() + " stops");
            }
        }
        assertEquals(114, 144 * 60 / PIECE.beatsPerMinute(), 1, "the storm begins after almost two minutes");
    }

    /** Step 2: viola, violin 2, violin 1, wind instruments. Every time, bar 1, 25, 49 or 73. */
    @Test
    public void testTheTuneClimbs() {
        assertEquals(List.of("High winds 73", "Low winds 73", "Violin 1 49", "Violin 2 25", "Viola 1"),
                TUNE.stream().map(place -> place.voice() + " " + (int) (place.start() / 2 + 1)).toList());
    }

    /** Step 2: one octave higher in every round, and four octaves at the same time in the last one. */
    @Test
    public void testTheTuneGoesUpAnOctave() {
        assertEquals(List.of(52), keys("Viola", 0));
        assertEquals(List.of(64), keys("Violin 2", 48));
        assertEquals(List.of(76), keys("Violin 1", 96));
        assertEquals(List.of(64, 76, 88), keys("High winds", 144));
        assertEquals(List.of(52, 64), keys("Low winds", 144));
    }

    /** Step 3: without the tune, most of the fast notes are still there. A fast note is shorter than half a beat, or half a beat. */
    @Test
    public void testWithoutTheTune() {
        assertTrue(fast(false) > 2 * fast(true), fast(false) + " and " + fast(true));
    }

    private static long fast(boolean inTheTune) {
        return PIECE.voices().stream().mapToLong(voice -> voice.notes().stream()
                .filter(n -> !n.isRest() && n.start() >= 144 && n.beats() <= 0.5)
                .filter(n -> TUNE.stream().anyMatch(place -> place.voice().equals(voice.name()) && place.has(n.start())) == inTheTune)
                .count()).sum();
    }

    /** Step 4: the storm on the page. In every round, there are more notes. */
    @Test
    public void testMyStorm() {
        assertArrayEquals(new int[] {20, 40, 44, 104, 136}, rounds(WhisperToStorm.myStorm()));
        assertArrayEquals(new int[] {136, 104, 44, 40, 20}, rounds(WhisperToStorm.backwards()));
    }

    private static int[] rounds(Piece piece) {
        return IntStream.range(0, 5).map(round -> piece.voices().stream()
                .mapToInt(voice -> count(piece, voice, 4 * round + 1, 4 * round + 4)).sum()).toArray();
    }

    /** Extra challenge: in Bach's prelude, every bar has 16 notes, until the last one. Both voices play from the start, at one loudness. */
    @Test
    public void testAnotherMap() {
        Piece bach = Pieces.get("classical/bach/prelude_in_c");
        for (int bar = 1; bar < bach.bars(); bar++) {
            int number = bar;
            assertEquals(16, bach.voices().stream().mapToInt(voice -> count(bach, voice, number, number)).sum(), "bar " + bar);
        }
        assertTrue(bach.voices().stream().allMatch(voice -> firstBar(bach, voice) == 1));
        assertTrue(bach.voices().stream().allMatch(voice -> voice.loudness().isEmpty()));
    }

    private static int count(Piece piece, Voice voice, int firstBar, int lastBar) {
        double bar = (piece.meter().beats() * 4.0 / piece.meter().beatNote());
        return voice.notes().stream().filter(n -> n.start() >= (firstBar - 1) * bar - 1e-6 && n.start() < lastBar * bar - 1e-6)
                .mapToInt(n -> n.notes().size()).sum();
    }

    private static int firstBar(Voice voice) {
        return firstBar(PIECE, voice);
    }

    private static int firstBar(Piece piece, Voice voice) {
        double start = voice.notes().stream().filter(n -> !n.isRest()).findFirst().map(TimedNotes::start).orElseThrow();
        return (int) (start / (piece.meter().beats() * 4.0 / piece.meter().beatNote())) + 1;
    }

    private static List<Integer> keys(String voice, double beat) {
        return PIECE.voice(voice).notes().stream().filter(n -> n.start() == beat).findFirst().orElseThrow()
                .notes().stream().map(note -> note.midi()).sorted().toList();
    }
}
