package jquanta.music.exercises.level1;

import jquanta.common.sound.SimpleSound;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TwoHandsTest {

    /** Steps 1 and 2: four rounds of 2 seconds, and the hands meet only at the start of a round. */
    @Test
    public void testTheTwoHands() {
        SimpleSound sound = TwoHands.together(3, 2, 30, 4);
        assertEquals(4, sound.beats(), 1e-9);
        assertEquals(8, sound.beats() * 60 / 30, 1e-9);
        assertEquals(List.of(TwoHands.LEFT, TwoHands.RIGHT), sound.notesAt(1.01).stream().sorted().toList());
    }

    /** Step 1: without the 1.0, Java rounds down, and all notes of a round come at the same time. */
    @Test
    public void testWholeNumbers() {
        assertEquals(List.of(0, 0, 0, 1), List.of(0 / 3, 1 / 3, 2 / 3, 3 / 3));
    }

    /** Steps 3 and 4: the pictures, and the long, short, short, long that is the same backwards. */
    @Test
    public void testThePictures() {
        assertEquals("x.x.x.", TwoHands.row(3, 6));
        assertEquals("x..x..", TwoHands.row(2, 6));
        String both = TwoHands.both("x.x.x.", "x..x..");
        assertEquals("x.xxx.", both);
        assertEquals(List.of(2, 1, 1, 2), lengths(both));
        assertEquals(lengths(both).reversed(), lengths(both));
        // Smaller numbers of steps don't fit
        assertEquals(6, TwoHands.stepsFor(3, 2));
    }

    /** How many steps from each x to the next one? */
    private static List<Integer> lengths(String row) {
        return Arrays.stream(row.substring(1).split("x")).map(dots -> dots.length() + 1).toList();
    }

    /** Step 5: the table on the page, and the chart of 4 against 1 to 12. */
    @Test
    public void testOtherPairs() {
        int[][] table = {{4, 2, 4, 4}, {3, 2, 6, 4}, {4, 3, 12, 6}, {5, 4, 20, 8}, {6, 4, 12, 8}, {8, 4, 8, 8},
                {8, 7, 56, 14}};
        for (int[] row : table) {
            assertEquals(row[2], TwoHands.stepsFor(row[0], row[1]));
            assertEquals(row[3], TwoHands.sounds(row[0], row[1]));
        }
        int[] chart = new int[12];
        Arrays.setAll(chart, i -> TwoHands.stepsFor(4, i + 1));
        assertArrayEquals(new int[] {4, 4, 12, 4, 20, 12, 28, 8, 36, 20, 44, 12}, chart);
        assertEquals("x.xxx.x.xxx.", TwoHands.both(TwoHands.row(6, 12), TwoHands.row(4, 12)));
    }

    /** Extra challenge: for all pairs up to 12, right x left = steps x meetings, and right + left = sounds + meetings. */
    @Test
    public void testTheRules() {
        for (int right = 1; right <= 12; right++) {
            for (int left = 1; left <= 12; left++) {
                int meetings = right + left - TwoHands.sounds(right, left);
                assertEquals(right * left, TwoHands.stepsFor(right, left) * meetings);
            }
        }
    }

    /** Step 6: with 110 rounds in a second, the hands play 330 and 220 notes, and those are the keys 64 and 57. */
    @Test
    public void testFasterAndFaster() {
        assertEquals(25, 500 / 60.0 * 3, 1e-9);
        assertEquals(17, 500 / 60.0 * 2, 0.5);
        assertEquals(330, frequency(64), 0.5);
        assertEquals(220, frequency(57), 1e-9);
        assertEquals(7, 64 - 57);
        // The table: 2 against 1, 3 against 2, 4 against 3 and 5 against 4, all within 1 in 100
        int[][] pairs = {{2, 1, 12}, {3, 2, 7}, {4, 3, 5}, {5, 4, 4}};
        for (int[] pair : pairs) {
            double keys = 12 * Math.log((double) pair[0] / pair[1]) / Math.log(2);
            assertEquals(pair[2], Math.round(keys));
            assertEquals((double) pair[0] / pair[1], frequency(57 + pair[2]) / frequency(57), 0.011);
        }
    }

    /** Extra challenge: 4, 5 and 6 notes together are a major chord, and they need 60 steps. */
    @Test
    public void testThreeHands() {
        assertEquals(60, TwoHands.stepsFor(TwoHands.stepsFor(4, 5), 6));
        assertEquals(5 / 4.0, frequency(61) / frequency(57), 0.011);
        assertEquals(6 / 4.0, frequency(64) / frequency(57), 0.011);
        assertTrue(TwoHands.stepsFor(3, 4) < TwoHands.stepsFor(5, 4));
    }

    private static double frequency(int key) {
        return 440 * Math.pow(2, (key - 69) / 12.0);
    }
}
