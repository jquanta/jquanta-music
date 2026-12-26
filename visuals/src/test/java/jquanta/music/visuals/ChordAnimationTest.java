package jquanta.music.visuals;

import jquanta.common.sound.Instrument;
import jquanta.music.Accidental;
import jquanta.music.Arpeggio;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Direction;
import jquanta.music.Interval;
import jquanta.music.Letter;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.ScaleKind;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.JPanel;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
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

    private static List<List<Integer>> everyHalfBeat(ChordAnimation music, double from, double to) {
        List<List<Integer>> notes = new ArrayList<>();
        for (double beat = from; beat < to; beat += 0.5) {
            notes.add(music.notesAt(beat + 0.25));
        }
        return notes;
    }

    /** The left hand starts, and four notes up and back are seven notes: eight halves of a beat. */
    @Test
    public void testAnArpeggioPlaysOneNoteAtATime() {
        ChordAnimation music = new ChordAnimation("Broken chords", Scale.minor(A), 100);
        Chord chord = Chord.minor(A);
        music.addArpeggio(4, chord, List.of(A.inOctave(2), A.inOctave(3)), chord.notesFrom(A.inOctave(4), 4), Arpeggio.UP_AND_DOWN);
        music.add(4, Chord.minor(D), List.of(D.inOctave(3)));
        List<List<Integer>> expected = new ArrayList<>(List.of(List.of(45, 57)));
        Stream.of(69, 72, 76, 81, 76, 72, 69).map(note -> List.of(45, 57, note)).forEach(expected::add);
        assertEquals(expected, everyHalfBeat(music, 0, 4));
        assertEquals(List.of(50), music.notesAt(4));
        assertTrue(differ(picture(music, 0.25), picture(music, 0.75)));
    }

    /** The notes that Java chooses are the same as in the chord that sounds all at once, and so is the way to the next chord. */
    @Test
    public void testAnArpeggioHasTheSameVoicesAsAChord() {
        ChordAnimation together = new ChordAnimation("Together", Scale.minor(A), 100);
        ChordAnimation broken = new ChordAnimation("Broken", Scale.minor(A), 100);
        for (ChordAnimation music : List.of(together, broken)) {
            music.setDirection(Direction.DOWN);
        }
        for (Chord chord : List.of(Chord.minor(A), Chord.minor(D), new Chord(B, ChordQuality.HALF_DIMINISHED_SEVENTH), Chord.major(E))) {
            double start = together.steps().size() * 4;
            together.add(4, chord);
            broken.addArpeggio(4, chord, Arpeggio.UP);
            List<Integer> all = together.notesAt(start);
            for (int i = 0; i < 4; i++) {
                int next = i < 3 ? all.get(i + 1) : all.get(1) + 12;
                assertEquals(List.of(all.getFirst(), next), broken.notesAt(start + i));
            }
        }
    }

    @Test
    public void testAMistakeInAnArpeggioAddsNothing() {
        ChordAnimation music = new ChordAnimation("Nothing", C_MAJOR, 100);
        Chord c = Chord.major(C);
        List<Note> low = List.of(C.inOctave(3));
        List<Note> high = c.notesFrom(C.inOctave(4), 4);
        assertThrows(IllegalArgumentException.class, () -> music.addArpeggio(4, c, low, List.of(), Arpeggio.UP));
        assertThrows(IllegalArgumentException.class, () -> music.addArpeggio(4, c, List.of(), high, Arpeggio.UP));
        assertThrows(IllegalArgumentException.class, () -> music.addArpeggio(4, c, low, List.of(D.inOctave(4)), Arpeggio.UP));
        assertThrows(IllegalArgumentException.class, () -> music.addArpeggio(0, c, low, high, Arpeggio.UP));
        assertEquals(List.of(), music.steps());
        assertEquals(List.of(), music.notesAt(0));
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
            assertEquals(4, step.notes().size());
            // Four voices can't play five notes, so then some are left out
            assertEquals(Math.min(4, step.chord().notes().size()),
                    step.notes().stream().map(Note::pitchClass).distinct().count(), step.toString());
            assertEquals(step.notes().stream().sorted().toList(), step.notes());
        }
        picture(music, 3.9);
        picture(music, 40);
    }

    /** Every kind of chord can also be the first one. */
    @Test
    public void testEveryKindOfChordCanStart() {
        for (ChordQuality quality : ChordQuality.values()) {
            ChordAnimation music = new ChordAnimation("One", C_MAJOR, 100);
            music.add(1, new Chord(G, quality));
            List<Note> notes = music.steps().getFirst().notes();
            assertEquals(4, notes.size());
            assertEquals(notes.stream().sorted().toList(), notes);
        }
    }

    /** What musicians leave out if a chord has more notes than there are voices. */
    @Test
    public void testTheNotesThatMatterMost() {
        assertEquals(List.of(E, B_FLAT, D), Player.upperNames(new Chord(C, ChordQuality.DOMINANT_NINTH)));
        assertEquals(List.of(E, A, D), Player.upperNames(new Chord(C, ChordQuality.SIXTH_NINTH)));
        assertEquals(List.of(B_FLAT, D, F), Player.upperNames(new Chord(C, ChordQuality.DOMINANT_ELEVENTH)));
        assertEquals(List.of(E_FLAT, B_FLAT, F), Player.upperNames(new Chord(C, ChordQuality.MINOR_ELEVENTH)));
        assertEquals(List.of(E, B_FLAT, A), Player.upperNames(new Chord(C, ChordQuality.DOMINANT_THIRTEENTH)));
        assertEquals(List.of(E_FLAT, B_FLAT, A), Player.upperNames(new Chord(C, ChordQuality.MINOR_THIRTEENTH)));
    }

    /** Esus4 has no place on the wheel, so the ball waits at B° and then goes to E. */
    @Test
    public void testAChordWithoutAPlaceStaysWhereTheMusicWas() {
        ChordAnimation music = new ChordAnimation("Wait", C_MAJOR, 100);
        music.add(2, new Chord(E, ChordQuality.SUSPENDED_FOURTH));
        music.add(2, new Chord(B, ChordQuality.HALF_DIMINISHED_SEVENTH));
        music.add(2, new Chord(E, ChordQuality.SUSPENDED_FOURTH));
        music.add(2, Chord.major(E));
        var way = ChordWheel.way(music.steps());
        assertTrue(way.get(0).isEmpty());
        assertEquals(new ChordWheel.Place(ChordWheel.Ring.DIMINISHED, 0), way.get(1).orElseThrow());
        assertEquals(way.get(1), way.get(2));
        assertEquals(new ChordWheel.Place(ChordWheel.Ring.MAJOR, 4), way.get(3).orElseThrow());
        picture(music, 1);
        picture(music, 5.5);
    }

    /** A well-known row of chords, in which every root is a fifth below the last one. */
    @Test
    public void testDownAndUp() {
        for (Direction direction : List.of(Direction.DOWN, Direction.UP)) {
            ChordAnimation music = new ChordAnimation("One way", Scale.minor(A), 100);
            music.setDirection(direction);
            List.of(Chord.minor(A), Chord.minor(D), Chord.major(G), Chord.major(C), Chord.major(F),
                    new Chord(B, ChordQuality.HALF_DIMINISHED_SEVENTH), new Chord(E, ChordQuality.SUSPENDED_FOURTH),
                    Chord.major(E)).forEach(chord -> music.add(2, chord));
            List<Step> steps = music.steps();
            for (int i = 1; i < steps.size(); i++) {
                for (int voice = 1; voice < 4; voice++) {
                    int move = steps.get(i).notes().get(voice).minus(steps.get(i - 1).notes().get(voice)).semitones();
                    assertTrue(direction == Direction.DOWN ? move <= 0 : move >= 0, steps.toString());
                }
            }
        }
    }

    /** Whatever the chords are, there is a way, and all voices stay above the lowest one. */
    @Test
    public void testThereIsAlwaysAWay() {
        for (Direction direction : Direction.values()) {
            ChordAnimation music = new ChordAnimation("Long", C_MAJOR, 100);
            music.setDirection(direction);
            for (ChordQuality first : ChordQuality.values()) {
                for (ChordQuality second : ChordQuality.values()) {
                    music.add(1, new Chord(E_FLAT, first));
                    music.add(1, new Chord(A, second));
                }
            }
            for (Step step : music.steps()) {
                assertEquals(step.notes().stream().sorted().distinct().toList(), step.notes());
                assertTrue(step.notes().getLast().midi() <= C.inOctave(6).midi(), step.toString());
            }
        }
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

    /** The chords get smaller, to make room for the sharps and flats around them. */
    @Test
    public void testAClickFindsTheChordInsideTheKeySignatures() {
        ChordWheel wheel = new ChordWheel(C_MAJOR);
        wheel.addSignatures();
        assertEquals(Optional.empty(), wheel.chordAt(0, -90, 0, 0, 100));
        assertEquals(Optional.of(Chord.major(C)), wheel.chordAt(0, -90 * 0.76, 0, 0, 100));
        assertEquals(Optional.of(Chord.minor(A)), wheel.chordAt(0, -60 * 0.76, 0, 0, 100));
    }

    /** The sharps and flats belong to the name that you read next to them. */
    @Test
    public void testTheKeySignatures() {
        assertEquals(List.of(C, G, D, A, E, B, F_SHARP, D_FLAT, A_FLAT, E_FLAT, B_FLAT, F), signatures(C_MAJOR));
        assertEquals(G_FLAT, signatures(Scale.major(G_FLAT)).get(6));
        assertEquals(C_SHARP, signatures(Scale.major(F_SHARP)).get(7));
        // G♯ is a chord of C♯ major, but a key with eight sharps doesn't exist
        assertEquals(A_FLAT, signatures(Scale.major(C_SHARP)).get(8));
    }

    private static List<PitchClass> signatures(Scale key) {
        ChordWheel wheel = new ChordWheel(key);
        return IntStream.range(0, 12).mapToObj(wheel::signature).toList();
    }

    @Test
    public void testTheKeySignaturesAreInThePicture() {
        ChordAnimation music = fourChords();
        BufferedImage without = picture(music, 2);
        music.addKeySignatures();
        BufferedImage with = picture(music, 2);
        // At the top, in the corner next to the clef: the key of the music is blue
        assertEquals(Colors.IN_KEY.getRGB(), with.getRGB(244, 40));
        assertFalse(without.getRGB(244, 40) == with.getRGB(244, 40));
    }

    /** All keys with up to seven sharps or flats. */
    @Test
    public void testThePictureOfEveryKey() {
        PitchClass major = new PitchClass(Letter.C, Accidental.FLAT);
        for (int i = 0; i < 15; i++) {
            PitchClass minor = major.minus(Interval.MINOR_THIRD);
            for (Scale key : List.of(Scale.major(major), Scale.minor(minor), new Scale(minor, ScaleKind.HARMONIC_MINOR))) {
                ChordAnimation music = new ChordAnimation(key.toString(), key, 100);
                key.chords().forEach(chord -> music.add(1, chord));
                music.addKeySignatures();
                picture(music, 4);
            }
            major = major.plus(Interval.PERFECT_FIFTH);
        }
        assertEquals(new PitchClass(Letter.G, Accidental.SHARP), major);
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

    /** Without a window, you only hear it. It ends when the music is over, also on a computer without sound. */
    @Test
    public void testPlayNeedsNoWindow() {
        ChordAnimation chords = new ChordAnimation("Listen", C_MAJOR, 500);
        chords.add(1, Chord.major(C));
        TonnetzAnimation map = new TonnetzAnimation("Listen", 500);
        map.add(1, Chord.major(C));
        assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
            chords.play();
            map.play();
        });
        assertEquals(1, chords.steps().size());
    }
}
