package jquanta.music.visuals;

import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.visuals.Tonnetz.Triangle;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TonnetzTest {

    private static final Triangle C_MAJOR = new Triangle(0, 0, true);

    private static Step step(Chord chord) {
        return new Step(chord, 0, 1, List.<Note>of());
    }

    /** The corners of a triangle are the notes of its chord, for all 24 chords. */
    @Test
    public void testTheCornersAreTheNotesOfTheChord() {
        for (int root = 0; root < 12; root++) {
            for (boolean major : List.of(true, false)) {
                Triangle triangle = new Triangle(root, 0, major);
                List<Integer> corners = triangle.corners().stream()
                        .map(corner -> Math.floorMod(7 * corner[0] + 4 * corner[1], 12)).sorted().toList();
                assertEquals(triangle.chord().notes().stream().map(PitchClass::semitonesAboveC).sorted().toList(), corners);
            }
        }
    }

    /** The three neighbors of C share two notes with it, and are at the same distance. */
    @Test
    public void testTheNeighborsAreClosest() {
        List<Double> distances = Stream.of(Chord.minor(C), Chord.minor(E), Chord.minor(A))
                .map(chord -> Tonnetz.closest(chord, C_MAJOR).orElseThrow().distanceTo(C_MAJOR)).toList();
        distances.forEach(distance -> assertEquals(1 / Math.sqrt(3), distance, 1e-9));
        assertTrue(Tonnetz.closest(Chord.major(G), C_MAJOR).orElseThrow().distanceTo(C_MAJOR) > distances.getFirst());
    }

    @Test
    public void testAChordWithoutATriangleStaysWhereTheMusicWas() {
        assertEquals(Optional.empty(), Tonnetz.closest(new Chord(B, ChordQuality.DIMINISHED), C_MAJOR));
        List<Triangle> walk = Tonnetz.walk(List.of(step(Chord.major(F)), step(new Chord(B, ChordQuality.DIMINISHED))));
        assertEquals(walk.getFirst(), walk.getLast());
        for (ChordQuality quality : List.of(ChordQuality.SUSPENDED_FOURTH, ChordQuality.POWER,
                ChordQuality.DOMINANT_SEVENTH_FLAT_FIFTH)) {
            assertEquals(Optional.empty(), Tonnetz.closest(new Chord(E, quality), C_MAJOR));
        }
        // G7 is at the triangle of G
        assertEquals(Tonnetz.closest(Chord.major(G), C_MAJOR), Tonnetz.closest(new Chord(G, ChordQuality.DOMINANT_SEVENTH), C_MAJOR));
    }

    /** If you click the middle of a triangle, you get its chord. The first chord is in the middle of the picture. */
    @Test
    public void testAClickFindsTheChord() {
        assertEquals(Optional.of(Chord.minor(E)),
                new Tonnetz().chordAt(560, 280, 1120, 560, List.of(step(Chord.minor(E)))));
    }

    @Test
    public void testTheAnimationDrawsWhatSounds() {
        TonnetzAnimation map = new TonnetzAnimation("A walk", 90);
        map.add(2, Chord.major(C));
        map.add(2, Chord.minor(E));
        BufferedImage image = new BufferedImage(1120, 560, BufferedImage.TYPE_INT_RGB);
        map.draw(image.createGraphics(), 1120, 560, 0.5);
        int now = 0;
        for (int x = 0; x < 1120; x++) {
            for (int y = 0; y < 560; y++) {
                now += image.getRGB(x, y) == Colors.NOW.getRGB() ? 1 : 0;
            }
        }
        // One triangle has this color, and not the whole map
        assertTrue(now > 2000 && now < 12_000, "" + now);
        assertEquals("A walk", map.panel().getAccessibleContext().getAccessibleName());
    }
}
