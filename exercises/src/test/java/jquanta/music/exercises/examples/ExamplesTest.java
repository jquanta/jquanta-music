package jquanta.music.exercises.examples;

import static jquanta.music.PitchClass.C;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import jquanta.common.sound.SheetMusic;
import jquanta.music.Chord;
import jquanta.music.pieces.Voice;
import jquanta.music.visuals.ChordAnimation;
import jquanta.music.visuals.OnScreen;
import jquanta.music.visuals.TonnetzAnimation;
import org.junit.jupiter.api.Test;

/// Plays every example without a window, so an example can't break without anybody noticing.
public class ExamplesTest {

    @Test
    public void testChordAnimationExample() {
        ChordAnimation music = ChordAnimationExample.create();
        List<Chord> chords = OnScreen.chords(music);
        assertEquals("[G, Bm, C, D7, G, Em, Am, D7, G]", chords.toString());
        assertEquals(List.of(0.0, 1.0, 1.0, 3.0, 0.0, 1.0, 1.0, 3.0, 0.0),
                chords.stream().map(ChordAnimationExample::tension).toList());
        assertTrue(differ(OnScreen.picture(music, 1), OnScreen.picture(music, 7)), "the picture moves");
    }

    @Test
    public void testTonnetzAnimationExample() {
        List<Chord> walk = TonnetzAnimationExample.WALK;
        assertEquals(walk.getFirst(), walk.getLast());
        assertEquals(6, walk.stream().distinct().count());
        for (int i = 1; i < walk.size(); i++) {
            Chord before = walk.get(i - 1);
            assertTrue(walk.get(i).hasSoundOf(C), "every chord has a C");
            assertEquals(2, walk.get(i).notes().stream().filter(before::hasSoundOf).count(), before + " to " + walk.get(i));
        }
        TonnetzAnimation map = TonnetzAnimationExample.create();
        assertTrue(differ(OnScreen.picture(map, 1), OnScreen.picture(map, 7)), "the picture moves");
    }

    @Test
    public void testPieceSheetExample() {
        SheetMusic sheet = PieceSheetExample.create();
        assertEquals(PieceSheetExample.PIECE.beats(), sheet.beats(), 1e-9, "a beat is a quarter note in 2/4");
        assertEquals(24, barsOfRest(PieceSheetExample.PIECE.voices().get(3)), "the second violins join in bar 25");
        assertEquals(48, barsOfRest(PieceSheetExample.PIECE.voices().get(2)), "the first violins join in bar 49");
        for (Voice wind : PieceSheetExample.PIECE.voices().subList(0, 2)) {
            assertEquals(64, barsOfRest(wind), wind.name());
        }
        for (Voice low : PieceSheetExample.PIECE.voices().subList(4, 7)) {
            assertEquals(0, barsOfRest(low), low.name());
        }
    }

    /// How many whole bars this voice waits before its first note.
    private static int barsOfRest(Voice voice) {
        double start = voice.notes().stream().filter(moment -> !moment.isRest()).findFirst().orElseThrow().start();
        return (int) (start / PieceSheetExample.PIECE.meter().beats());
    }

    private static boolean differ(BufferedImage one, BufferedImage other) {
        int[] a = one.getRGB(0, 0, one.getWidth(), one.getHeight(), null, 0, one.getWidth());
        int[] b = other.getRGB(0, 0, other.getWidth(), other.getHeight(), null, 0, other.getWidth());
        return !Arrays.equals(a, b);
    }
}
