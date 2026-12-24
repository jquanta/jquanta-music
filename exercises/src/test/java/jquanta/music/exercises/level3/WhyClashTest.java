package jquanta.music.exercises.level3;

import jquanta.music.exercises.level3.WhyClash.Tone;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WhyClashTest {

    /** With two digits, as on the page. */
    private static double rounded(double roughness) {
        return Math.round(roughness * 100) / 100.0;
    }

    /** The top is at about 22 Hz, or 1.4 keys. After it, the curve only goes down. */
    @Test
    public void testTwoPureTones() {
        double top = 0;
        double most = 0;
        for (double difference = 0; difference <= 600; difference += 0.5) {
            double here = WhyClash.roughness(new Tone(WhyClash.MIDDLE_C, 1), new Tone(WhyClash.MIDDLE_C + difference, 1));
            if (here > most) {
                assertEquals(difference, top + (difference == 0.5 ? difference : 0.5), 1e-9);
                most = here;
                top = difference;
            }
        }
        assertEquals(22.5, top, 0.6);
        assertEquals(1.4, 12 * Math.log((WhyClash.MIDDLE_C + top) / WhyClash.MIDDLE_C) / Math.log(2), 0.05);
    }

    /** The valleys are at the simple fractions, and there is one more near 1.75. */
    @Test
    public void testTheValleys() {
        double[] expected = {6.0 / 5, 5.0 / 4, 4.0 / 3, 3.0 / 2, 5.0 / 3, 1.75, 2};
        assertArrayEquals(expected, WhyClash.dips(WhyClash.MIDDLE_C).stream().mapToDouble(dip -> dip).toArray(), 0.0015);
    }

    /** The table of step 4. */
    @Test
    public void testTheKeys() {
        double[] middle = {0.09, 3.77, 2.65, 2.08, 1.91, 1.27, 1.87, 0.63, 1.75, 1.13, 1.37, 1.83, 0.05};
        double[] low = {2.58, 5.78, 6.42, 5.86, 5.43, 5.03, 5.12, 3.79, 4.47, 3.97, 4.04, 3.41, 1.46};
        for (int keys = 0; keys <= 12; keys++) {
            assertEquals(middle[keys], rounded(WhyClash.interval(60, keys)));
            assertEquals(low[keys], rounded(WhyClash.interval(36, keys)));
        }
    }

    /** The table of step 5. */
    @Test
    public void testTheChords() {
        Map<String, Double> expected = Map.of("major", 4.27, "minor", 4.41, "augmented", 5.30, "diminished", 5.76,
                "dominant seventh", 8.79, "three neighbors", 10.14);
        assertEquals(expected.keySet(), WhyClash.chords().keySet());
        WhyClash.chords().forEach((name, keys) -> assertEquals(expected.get(name), rounded(WhyClash.chord(keys)), name));
    }

    /** The extra challenge: of the 55 chords, 60 67 70 is the smoothest. */
    @Test
    public void testTheSmoothestChord() {
        List<int[]> chords = new ArrayList<>();
        for (int middle = 61; middle < 72; middle++) {
            for (int high = middle + 1; high < 72; high++) {
                chords.add(new int[] {60, middle, high});
            }
        }
        assertEquals(55, chords.size());
        chords.sort((one, other) -> Double.compare(WhyClash.chord(one), WhyClash.chord(other)));
        assertArrayEquals(new int[] {60, 67, 70}, chords.getFirst());
        assertTrue(WhyClash.chord(60, 64, 67) > WhyClash.chord(60, 67, 70));
    }
}
