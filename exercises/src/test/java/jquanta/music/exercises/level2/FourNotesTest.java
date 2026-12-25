package jquanta.music.exercises.level2;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;
import jquanta.music.visuals.PieceSound;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FourNotesTest {

    private static final List<Voice> VOICES = FourNotes.OPENING.voices();

    /** Step 1: our four notes are the same as in the piece, half a beat after the start. */
    @Test
    public void testTheMotif() {
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 216);
        FourNotes.addMotif(sound, 0, 67, 63, 4);
        assertEquals(6, sound.beats(), 1e-9);
        assertEquals(List.of(), sound.notesAt(0.2));
        for (double beat = 0.75; beat < 2; beat += 0.5) {
            assertEquals(List.of(67), sound.notesAt(beat));
        }
        assertEquals(List.of(63), sound.notesAt(2.1));
        assertEquals("[G4]", VOICES.getFirst().notes().get(1).notes().toString());
        assertEquals(216, FourNotes.OPENING.beatsPerMinute());
    }

    /** Step 2: 42 beats, and violin 1 is silent in bars 6, 7 and 11. With the fermatas it is longer. */
    @Test
    public void testTheVoices() {
        assertEquals(List.of("Violin 1", "Violin 2", "Viola", "Cello"), VOICES.stream().map(Voice::name).toList());
        assertEquals(21, FourNotes.OPENING.bars());
        SimpleSound sound = new SimpleSound(Instrument.STRINGS, 216);
        VOICES.forEach(voice -> FourNotes.addVoice(sound, voice));
        assertEquals(42, sound.beats(), 1e-9);
        assertTrue(PieceSound.of(FourNotes.OPENING, Instrument.STRINGS).beats() > 42);
        List<Integer> silent = IntStream.rangeClosed(1, 21).filter(bar -> VOICES.getFirst().notes().stream()
                .noneMatch(n -> !n.isRest() && n.start() < 2 * bar && n.end() > 2 * bar - 2)).boxed().toList();
        assertEquals(List.of(6, 7, 11), silent);
    }

    /** Steps 3 and 4: 22 motifs, so 88 of the 113 notes. That is 78%. */
    @Test
    public void testHowManyMotifs() {
        assertArrayEquals(new int[] {7, 6, 6, 3}, VOICES.stream().mapToInt(FourNotes::countMotifs).toArray());
        assertArrayEquals(new int[] {32, 31, 30, 20}, VOICES.stream().mapToInt(FourNotes::countNotes).toArray());
        assertEquals(113, VOICES.stream().mapToInt(FourNotes::countNotes).sum());
        assertEquals(78, Math.round(100.0 * 4 * 22 / 113));
        // No note is in two motifs, because the last one is long and the others are short
        for (Voice voice : VOICES) {
            for (int i = 0; i < voice.notes().size(); i++) {
                for (int j = i + 1; j < i + 4; j++) {
                    assertFalse(FourNotes.isMotif(voice.notes(), i) && FourNotes.isMotif(voice.notes(), j));
                }
            }
        }
    }

    /** Step 5: the picture with one row for each voice. From bar 6 to bar 18, only bars 9 and 13 have no new motif. */
    @Test
    public void testWhoPlaysIt() {
        assertEquals("""
                #.#....#...#.#.#.#...
                #.#..#...#....#..#...
                #.#...#...#...#.#....
                #.#..............#...""", VOICES.stream().map(FourNotes::row).collect(Collectors.joining("\n")));
        List<Integer> empty = IntStream.rangeClosed(6, 18).filter(bar -> VOICES.stream()
                .noneMatch(voice -> FourNotes.row(voice).charAt(bar - 1) == '#')).boxed().toList();
        assertEquals(List.of(9, 13), empty);
    }

    /** Step 6: 10 motifs of our own. */
    @Test
    public void testOurOwnPiece() {
        assertEquals(26, FourNotes.ownPiece().beats(), 1e-9);
    }

    /** Three short notes on the same key: 15 of the 22. And 18 times, the long note is lower than the one before it. */
    @Test
    public void testWhatChanges() {
        int same = 0;
        int down = 0;
        for (Voice voice : VOICES) {
            for (int i = 0; i < voice.notes().size(); i++) {
                if (FourNotes.isMotif(voice.notes(), i)) {
                    same += FourNotes.isSameKey(voice.notes(), i) ? 1 : 0;
                    down += voice.notes().get(i + 3).notes().getFirst().midi() < voice.notes().get(i + 2).notes().getFirst().midi() ? 1 : 0;
                }
            }
        }
        assertEquals(15, same);
        assertEquals(18, down);
    }

    /** The extra challenges: about 5 motifs are left in an order by chance, and never 22. The Prelude by Bach has none. */
    @Test
    public void testTheExtraChallenges() {
        Random random = new Random(1);
        int[] counts = IntStream.range(0, 10_000).map(i -> FourNotes.shuffled(random)).toArray();
        assertEquals(5, Arrays.stream(counts).average().orElseThrow(), 0.3);
        assertTrue(Arrays.stream(counts).max().orElseThrow() < 22);
        assertEquals(0, Pieces.get("classical/bach/prelude_in_c").voices().stream().mapToInt(FourNotes::countMotifs).sum());
    }
}
