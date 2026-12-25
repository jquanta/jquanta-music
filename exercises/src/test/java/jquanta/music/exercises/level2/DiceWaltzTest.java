package jquanta.music.exercises.level2;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.Voice;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DiceWaltzTest {

    private static final int[] ALL = IntStream.rangeClosed(1, 176).toArray();

    /** Step 1: 7 comes six times as often as 2. */
    @Test
    public void testTwoDice() {
        Random random = new Random(1);
        int[] counts = new int[13];
        for (int i = 0; i < 360_000; i++) {
            counts[DiceWaltz.throwDice(random)]++;
        }
        assertEquals(0, counts[0] + counts[1]);
        assertEquals(10_000, counts[2], 500);
        assertEquals(60_000, counts[7], 1_000);
        assertEquals(10_000, counts[12], 500);
    }

    /** Step 2: each bar is in the table once, and the waltz has the bars that the dice choose. */
    @Test
    public void testTheTable() {
        assertEquals(176, DiceWaltz.BARS.bars());
        assertArrayEquals(ALL, Arrays.stream(DiceWaltz.TABLE).flatMapToInt(Arrays::stream).sorted().toArray());
        int[] waltz = DiceWaltz.compose(new Random(5));
        assertEquals(16, waltz.length);
        for (int place = 1; place <= 16; place++) {
            int number = waltz[place - 1];
            assertTrue(Arrays.stream(DiceWaltz.column(place)).anyMatch(n -> n == number));
        }
        // All throws are 7
        assertArrayEquals(new int[] {104, 157, 27, 167, 154, 68, 118, 91, 138, 71, 150, 29, 101, 162, 23, 151}, DiceWaltz.TABLE[5]);
    }

    /** Step 2: bar 96 is E C G in the right hand, and C in the left hand. A waltz has 48 beats, so 16 seconds. */
    @Test
    public void testTheSound() {
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 180);
        DiceWaltz.addBar(sound, 0, 96);
        assertEquals(List.of(48, 76), sound.notesAt(0.5).stream().sorted().toList());
        assertEquals(List.of(48, 72), sound.notesAt(1.5).stream().sorted().toList());
        assertEquals(List.of(67), sound.notesAt(2.5));
        for (int dice = 0; dice < 11; dice++) {
            assertTrue(DiceWaltz.sound(DiceWaltz.TABLE[dice]).beats() > 45);
        }
        assertEquals(180, DiceWaltz.BARS.beatsPerMinute());
        assertEquals(16, 48 * 60 / 180);
    }

    /** Step 3: the big numbers. At two places, many of the bars are the same. */
    @Test
    public void testHowManyWaltzes() {
        assertEquals(45_949_729_863_572_161L, DiceWaltz.waltzes());
        assertEquals(23.3, DiceWaltz.yearsToHear(DiceWaltz.waltzes()) / 1e9, 0.05);
        assertEquals(1, DiceWaltz.different(DiceWaltz.column(8)));
        assertEquals(2, DiceWaltz.different(DiceWaltz.column(16)));
        for (int place = 1; place < 16; place++) {
            assertEquals(place == 8 ? 1 : 11, DiceWaltz.different(DiceWaltz.column(place)));
        }
        assertEquals(759_499_667_166_482L, DiceWaltz.differentWaltzes());
        assertEquals(385, DiceWaltz.yearsToHear(DiceWaltz.differentWaltzes()) / 1e6, 0.5);
    }

    /** Step 4: the same chords in every waltz. */
    @Test
    public void testTheSecretPlan() {
        assertEquals("C C G7 C D7 G7 D7 G7 D7 G7 C G7 C C G7 C", IntStream.rangeClosed(1, 16)
                .mapToObj(place -> DiceWaltz.bestChord(place).toString()).collect(Collectors.joining(" ")));
        int[] percent = IntStream.rangeClosed(1, 16)
                .map(place -> (int) Math.round(100 * DiceWaltz.fit(DiceWaltz.column(place), DiceWaltz.bestChord(place)))).toArray();
        assertArrayEquals(new int[] {94, 95, 84, 92, 99, 93, 70, 78, 99, 99, 97, 87, 96, 95, 81, 100}, percent);
        assertEquals(100, Math.round(100 * DiceWaltz.fit(new int[] {96}, DiceWaltz.CHORDS.getFirst())));
    }

    /** Step 5: with the table, about 90% of the notes belong to the chord. With bars from anywhere, about 55%. */
    @Test
    public void testAnyBars() {
        assertArrayEquals(new long[] {61, 51, 48},
                DiceWaltz.CHORDS.stream().mapToLong(chord -> Math.round(100 * DiceWaltz.fit(ALL, chord))).toArray());
        Random random = new Random(3);
        double table = 0;
        double any = 0;
        for (int i = 0; i < 1_000; i++) {
            table += fitWithPlan(DiceWaltz.compose(random)) / 10;
            any += fitWithPlan(DiceWaltz.anyBars(random)) / 10;
        }
        assertEquals(90, table, 1);
        assertEquals(55, any, 1);
    }

    private static double fitWithPlan(int[] waltz) {
        return IntStream.rangeClosed(1, 16)
                .mapToDouble(place -> DiceWaltz.fit(new int[] {waltz[place - 1]}, DiceWaltz.bestChord(place))).average().orElseThrow();
    }

    /** Step 6: 8 bars of 3 beats, and 1,679,616 waltzes. */
    @Test
    public void testOurOwnGame() {
        assertEquals(24, DiceWaltz.ownWaltz(new Random(1)).beats(), 1e-9);
        assertEquals(6, DiceWaltz.PATTERNS.length);
        assertEquals(1_679_616, (long) Math.pow(6, 8));
    }

    /** The extra challenges: 137 different bars, and the waltz with only sevens. */
    @Test
    public void testTheExtraChallenges() {
        assertEquals(137, DiceWaltz.different(ALL));
        assertEquals(2_821_109_907_456L, (long) Math.pow(6, 16));
        for (Voice hand : DiceWaltz.BARS.voices()) {
            assertEquals(528, hand.notes().getLast().end(), 1e-6);
        }
    }
}
