package jquanta.music.exercises.level2;

import jquanta.common.Fraction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import static jquanta.music.exercises.level2.TwelveKeys.FIFTH;
import static jquanta.music.exercises.level2.TwelveKeys.MAJOR_THIRD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TwelveKeysTest {

    @Test
    public void testTwelveFifthsAreNotSevenOctaves() {
        assertEquals(129.746337890625, Math.pow(FIFTH, 12));
        assertEquals(1.014, Math.pow(FIFTH, 12) / 128, 0.0005);
        // On the piano, they are
        assertEquals(12 * 7, 7 * 12);
    }

    /** The miss as a fraction: 3 to the power 12, and 2 to the power 19. */
    @Test
    public void testTheMissExactly() {
        Fraction miss = new Fraction(1, 128);
        for (int i = 0; i < 12; i++) {
            miss = miss.times(new Fraction(3, 2));
        }
        assertEquals(new Fraction(531_441, 524_288), miss);
        assertEquals(TwelveKeys.missAfter(12), TwelveKeys.cents(miss.value()), 1e-9);
    }

    /** The table of step 4: every number of fifths with a smaller miss than all before it. */
    @Test
    public void testTheRecords() {
        List<Integer> records = new ArrayList<>();
        List<String> misses = new ArrayList<>();
        double closest = 1200;
        for (int fifths = 1; fifths <= 400; fifths++) {
            if (Math.abs(TwelveKeys.missAfter(fifths)) < closest) {
                closest = Math.abs(TwelveKeys.missAfter(fifths));
                records.add(fifths);
                misses.add(String.format(java.util.Locale.ROOT, "%.1f", TwelveKeys.missAfter(fifths)));
            }
        }
        assertEquals(List.of(1, 2, 5, 12, 41, 53, 306), records);
        assertEquals(List.of("-498.0", "203.9", "-90.2", "23.5", "-19.8", "3.6", "-1.8"), misses);
    }

    /** The table of step 5. */
    @Test
    public void testEqualSteps() {
        int[] keys = {10, 12, 19, 20, 31, 53};
        double[] fifths = {18.0, -2.0, -7.2, 18.0, -5.2, -0.1};
        double[] thirds = {-26.3, 13.7, -7.4, -26.3, 0.8, -1.4};
        for (int i = 0; i < keys.length; i++) {
            assertEquals(fifths[i], TwelveKeys.miss(keys[i], FIFTH), 0.051);
            assertEquals(thirds[i], TwelveKeys.miss(keys[i], MAJOR_THIRD), 0.051);
        }
        assertEquals(29, TwelveKeys.firstBetterThan(12));
        assertTrue(IntStream.range(2, 12).allMatch(few -> Math.abs(TwelveKeys.miss(few, FIFTH)) > 2));
    }

    /** The extra challenge: 59 has the best third, 53 the best sum, and below 50 it is 34, just before 31. */
    @Test
    public void testTheBestForBoth() {
        Comparator<Integer> byThird = Comparator.comparingDouble(keys -> Math.abs(TwelveKeys.miss(keys, MAJOR_THIRD)));
        Comparator<Integer> byBoth = Comparator.comparingDouble(keys -> Math.abs(TwelveKeys.miss(keys, MAJOR_THIRD))
                + Math.abs(TwelveKeys.miss(keys, FIFTH)));
        assertEquals(59, IntStream.rangeClosed(5, 60).boxed().min(byThird).orElseThrow());
        assertEquals(53, IntStream.rangeClosed(5, 60).boxed().min(byBoth).orElseThrow());
        assertEquals(List.of(34, 31), IntStream.range(5, 50).boxed().sorted(byBoth).limit(2).toList());
    }

    private static double allMisses(int keys) {
        return Math.abs(TwelveKeys.miss(keys, FIFTH)) + Math.abs(TwelveKeys.miss(keys, MAJOR_THIRD))
                + Math.abs(TwelveKeys.miss(keys, 6 / 5.0));
    }

    /** The extra challenge: with the minor third as well, these are better than all numbers before them. */
    @Test
    public void testWithTheMinorThird() {
        List<Integer> records = new ArrayList<>();
        double closest = 1200;
        for (int keys = 5; keys <= 60; keys++) {
            if (allMisses(keys) < closest) {
                closest = allMisses(keys);
                records.add(keys);
            }
        }
        assertEquals(List.of(5, 7, 12, 19, 31, 34, 53), records);
        double[] misses = {31.3, 14.7, 11.9, 7.9, 2.8};
        for (int i = 0; i < misses.length; i++) {
            assertEquals(misses[i], allMisses(records.get(i + 2)), 0.051);
        }
        assertEquals(0.1, Math.abs(TwelveKeys.miss(19, 6 / 5.0)), 0.06);
    }
}
