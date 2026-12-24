package jquanta.music.visuals;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Note;
import jquanta.music.Progression;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import javax.swing.JPanel;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ChordAnimationTest {

    private static final Scale C_MAJOR = Scale.major(C);

    private static ChordAnimation fourChords() {
        ChordAnimation music = new ChordAnimation("Four chords", C_MAJOR, 100);
        music.add(4, Progression.of(C_MAJOR, "I V vi IV"));
        return music;
    }

    static BufferedImage picture(ChordAnimation music, double beat) {
        BufferedImage image = new BufferedImage(1120, 560, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        music.draw(g, image.getWidth(), image.getHeight(), beat);
        g.dispose();
        return image;
    }

    private static boolean differ(BufferedImage one, BufferedImage other) {
        for (int x = 0; x < one.getWidth(); x++) {
            for (int y = 0; y < one.getHeight(); y++) {
                if (one.getRGB(x, y) != other.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    public void testTheChordsComeAfterEachOther() {
        List<Step> steps = fourChords().steps();
        assertEquals(List.of(0.0, 4.0, 8.0, 12.0), steps.stream().map(Step::start).toList());
        assertEquals("[C, G, Am, F]", steps.stream().map(Step::chord).toList().toString());
    }

    /** The lowest voice plays the root, and the others move at most two keys in these four chords. */
    @Test
    public void testTheVoices() {
        List<Step> steps = fourChords().steps();
        for (Step step : steps) {
            assertEquals(step.chord().root(), step.notes().getFirst().pitchClass());
            assertEquals(4, step.notes().size());
        }
        for (int i = 1; i < steps.size(); i++) {
            for (int voice = 1; voice < 4; voice++) {
                Note from = steps.get(i - 1).notes().get(voice);
                assertTrue(steps.get(i).notes().get(voice).minus(from).size() <= 2, steps.toString());
            }
        }
    }

    /** Every kind of chord fits after every other one, and all its notes sound, in order from low to high. */
    @Test
    public void testEveryKindOfChord() {
        ChordAnimation music = new ChordAnimation("All", C_MAJOR, 100);
        for (var root : List.of(C, F_SHARP, B, D_FLAT, A)) {
            for (ChordQuality quality : ChordQuality.values()) {
                music.add(1, new Chord(root, quality));
            }
        }
        for (Step step : music.steps()) {
            assertTrue(step.chord().notes().stream().allMatch(name ->
                    step.notes().stream().anyMatch(note -> note.pitchClass().equals(name))), step.toString());
            assertEquals(step.notes().stream().sorted().toList(), step.notes());
        }
        picture(music, 3.9);
        picture(music, 40);
    }

    @Test
    public void testYourOwnNotes() {
        ChordAnimation music = new ChordAnimation("Mine", C_MAJOR, 100);
        music.add(2, Chord.major(C), List.of(C.inOctave(3), E.inOctave(4)));
        assertEquals(2, music.steps().getFirst().notes().size());
        music.add(2, Chord.major(G));
        assertEquals(4, music.steps().getLast().notes().size());
        assertThrows(IllegalArgumentException.class, () -> music.add(2, Chord.major(C), List.of(D.inOctave(4))));
        assertThrows(IllegalArgumentException.class, () -> music.add(0, Chord.major(C)));
        assertEquals(2, music.steps().size(), "A wrong chord adds nothing");
    }

    @Test
    public void testThePictureMoves() {
        ChordAnimation music = fourChords();
        music.setInstrument(Instrument.GUITAR);
        assertTrue(differ(picture(music, 1), picture(music, 5)));
        assertFalse(differ(picture(music, 5), picture(music, 5)));
        picture(music, -1);
        picture(music, 16);
        picture(new ChordAnimation("Empty", C_MAJOR, 100), 0);
    }

    /** One step to the right on the wheel is a fifth up, and inside is the minor chord. */
    @Test
    public void testAClickFindsTheChord() {
        ChordWheel wheel = new ChordWheel(C_MAJOR);
        assertEquals(Optional.of(Chord.major(C)), wheel.chordAt(0, -90, 0, 0, 100));
        assertEquals(Optional.of(Chord.minor(A)), wheel.chordAt(0, -60, 0, 0, 100));
        assertEquals(Optional.of(new Chord(B, ChordQuality.DIMINISHED)), wheel.chordAt(0, -40, 0, 0, 100));
        assertEquals(Optional.of(Chord.major(A)), wheel.chordAt(90, 0, 0, 0, 100));
        assertEquals(Optional.of(Chord.major(F)), wheel.chordAt(-45, -78, 0, 0, 100));
        assertEquals(Optional.empty(), wheel.chordAt(0, 0, 0, 0, 100));
        assertEquals(Optional.empty(), wheel.chordAt(0, -110, 0, 0, 100));
        // In G♭ major, the bottom of the wheel is called G♭
        assertEquals(Optional.of(Chord.major(G_FLAT)), new ChordWheel(Scale.major(G_FLAT)).chordAt(0, 90, 0, 0, 100));
    }

    /** What is in the window can be made and drawn without a screen. */
    @Test
    public void testThePictureInTheWindow() {
        JPanel picture = fourChords().panel();
        assertEquals("Four chords", picture.getAccessibleContext().getAccessibleName());
        picture.setSize(picture.getPreferredSize());
        BufferedImage image = new BufferedImage(1120, 560, BufferedImage.TYPE_INT_RGB);
        picture.paint(image.createGraphics());
        assertEquals(Colors.BACKGROUND.getRGB(), image.getRGB(2, 2));
    }

    /** The curve keeps the number of a chord, and slides to the next one just before it starts. */
    @Test
    public void testTheTensionSlidesToTheNextChord() {
        List<Step> steps = fourChords().steps();
        double[] values = {0, 1, 2, 5};
        assertEquals(0, TensionCurve.valueAt(steps, values, 2));
        assertEquals(0.5, TensionCurve.valueAt(steps, values, 3.5), 1e-9);
        assertEquals(1, TensionCurve.valueAt(steps, values, 4));
        assertEquals(5, TensionCurve.valueAt(steps, values, 100));
    }

    @Test
    public void testTheTensionIsInThePicture() {
        ChordAnimation music = fourChords();
        BufferedImage without = picture(music, 2);
        music.setTension(chord -> chord.notes().size());
        BufferedImage with = picture(music, 2);
        assertEquals(new java.awt.Color(0xf6d9cd).getRGB(), with.getRGB(1000, 480));
        assertFalse(without.getRGB(1000, 480) == with.getRGB(1000, 480));
    }
}
