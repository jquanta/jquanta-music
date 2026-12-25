package jquanta.music.exercises.level2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import jquanta.music.Note;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OnePatternTest {

    private static int[] bar(int number) {
        return OnePattern.BARS[number - 1];
    }

    private static List<Integer> barsWith(int clashes) {
        return IntStream.rangeClosed(1, 32).filter(number -> OnePattern.clashes(bar(number)) == clashes).boxed().toList();
    }

    /** Step 1: five notes become eight. */
    @Test
    public void testThePattern() {
        assertArrayEquals(new int[] {60, 64, 67, 72, 76, 67, 72, 76}, OnePattern.pattern(bar(1)));
    }

    /** Step 2: 160 numbers become 512 notes, and the piece has 35 bars of four beats. */
    @Test
    public void testTheWholePiece() {
        assertEquals(32, OnePattern.BARS.length);
        assertTrue(Arrays.stream(OnePattern.BARS).allMatch(five -> five.length == 5));
        assertEquals(160, 32 * 5);
        assertEquals(512, Arrays.stream(OnePattern.BARS).mapToInt(five -> 2 * OnePattern.pattern(five).length).sum());
        assertEquals(35 * 4, OnePattern.wholePiece().beats(), 1e-9);
        // About two minutes
        assertEquals(2.1, 35 * 4.0 / OnePattern.BEATS_PER_MINUTE, 0.05);
        // The two lowest notes ring on, and every bar goes from low to high
        assertEquals(List.of(60, 64, 76), OnePattern.wholePiece().notesAt(1.9).stream().sorted().toList());
        for (int[] five : OnePattern.BARS) {
            assertArrayEquals(Arrays.stream(five).sorted().distinct().toArray(), five);
        }
    }

    /** Step 4: the table, the ten bars at rest, and the two bars with the most tension. */
    @Test
    public void testTheClashes() {
        assertEquals(List.of(0, 1, 2, 0), IntStream.rangeClosed(1, 4).mapToObj(n -> OnePattern.clashes(bar(n))).toList());
        assertEquals(List.of(1, 4, 5, 7, 11, 13, 15, 19, 25, 29), barsWith(0));
        assertEquals(List.of(23, 28), barsWith(4));
        assertEquals(List.of(), barsWith(3));
        // The notes of bar 23 are A flat, F, B, C and D, and four pairs of them clash
        assertArrayEquals(new int[] {44, 53, 59, 60, 62}, bar(23));
        assertEquals(1, OnePattern.distance(59, 60));
        assertEquals(2, OnePattern.distance(60, 62));
        assertEquals(6, OnePattern.distance(44, 62));
        assertEquals(6, OnePattern.distance(53, 59));
        // The longest time without rest: bars 20 to 24
        List<Integer> rest = new ArrayList<>(barsWith(0));
        int longest = IntStream.range(1, rest.size()).map(i -> rest.get(i) - rest.get(i - 1) - 1).max().orElseThrow();
        assertEquals(5, longest);
        assertEquals(1, IntStream.range(1, rest.size()).filter(i -> rest.get(i) - rest.get(i - 1) == 6).count());
    }

    /** Step 5: the bass goes down two octaves, and waits on G for eight bars. */
    @Test
    public void testTheBass() {
        assertEquals(60, bar(1)[0]);
        assertEquals(48, bar(19)[0]);
        assertEquals(36, bar(32)[0]);
        assertEquals(List.of(24, 25, 26, 27, 28, 29, 30, 31),
                IntStream.rangeClosed(1, 32).filter(number -> bar(number)[0] == 43 && number != 18).boxed().toList());
        assertEquals(43, bar(18)[0]);
        assertEquals(36, OnePattern.BAR_33[0]);
        assertEquals(36, OnePattern.BAR_34[0]);
        assertEquals(36, OnePattern.LAST_CHORD[0]);
        assertEquals(0, OnePattern.clashes(OnePattern.LAST_CHORD));
        assertEquals(16, OnePattern.BAR_33.length);
        assertEquals(16, OnePattern.BAR_34.length);
    }

    /** The extra challenges. */
    @Test
    public void testTheExtraChallenges() {
        for (int number = 7; number <= 11; number++) {
            assertTrue(OnePattern.sameShape(bar(number), bar(number + 8)));
            assertEquals(-7, bar(number + 8)[0] - bar(number)[0]);
        }
        assertTrue(OnePattern.sameShape(bar(1), bar(19)));
        assertEquals(-12, bar(19)[0] - bar(1)[0]);
        assertEquals(42, bar(22)[0]);
        assertEquals(44, bar(23)[0]);
        // C, E flat and G, with a G in the bass
        assertEquals(43, OnePattern.EXTRA_BAR[0]);
        assertEquals(List.of(0, 3, 7), Arrays.stream(OnePattern.EXTRA_BAR).map(note -> note % 12).distinct().sorted().boxed().toList());
    }

    /** The library has the same piece, as a text file. Every note starts at the same moment. */
    @Test
    public void testTheFileInTheLibraryHasTheSameNotes() {
        Piece piece = Pieces.get("classical/bach/prelude_in_c");
        List<List<Integer>> starting = new ArrayList<>();
        for (int sixteenth = 0; sixteenth < 34 * 16 + 1; sixteenth++) {
            double beat = sixteenth / 4.0;
            starting.add(piece.voices().stream().flatMap(voice -> voice.notes().stream()).filter(n -> n.start() == beat)
                    .flatMap(n -> n.notes().stream()).map(Note::midi).sorted().toList());
        }
        List<List<Integer>> expected = new ArrayList<>();
        for (int[] five : OnePattern.BARS) {
            for (int i = 0; i < 16; i++) {
                expected.add(List.of(OnePattern.pattern(five)[i % 8]));
            }
        }
        for (int note : OnePattern.BAR_33) {
            expected.add(List.of(note));
        }
        for (int note : OnePattern.BAR_34) {
            expected.add(List.of(note));
        }
        expected.add(Arrays.stream(OnePattern.LAST_CHORD).boxed().toList());
        assertEquals(expected, starting);
        assertEquals(OnePattern.wholePiece().beats(), piece.beats());
    }
}
