package jquanta.music.visuals;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import jquanta.common.sound.Clef;
import jquanta.common.sound.OnPaper;
import jquanta.common.sound.SheetMusic;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Arpeggio;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Interval;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Sheet music doesn't tell what is on it. So these tests write the same music by hand, and compare the two pictures.
public class ScoreTest {

    private static final int WIDTH = 1600;

    private static int[] pixels(SheetMusic music) {
        var image = OnPaper.picture(music, WIDTH);
        return image.getRGB(0, 0, WIDTH, image.getHeight(), null, 0, WIDTH);
    }

    private static void assertSamePicture(SheetMusic expected, SheetMusic actual) {
        assertArrayEquals(pixels(expected), pixels(actual));
    }

    /// Chords in a zigzag, with octaves in the left hand and arpeggios in the right hand.
    private static TonnetzAnimation zigzag() {
        List<Chord> chords = List.of(Chord.minor(A), Chord.minor(D), Chord.major(G), Chord.major(C), Chord.major(F),
                new Chord(B, ChordQuality.HALF_DIMINISHED_SEVENTH), new Chord(E, ChordQuality.SUSPENDED_FOURTH), Chord.major(E));
        List<Note> left = List.of(A.inOctave(3), D.inOctave(3), G.inOctave(3), C.inOctave(3), F.inOctave(3), B.inOctave(2),
                E.inOctave(3), E.inOctave(3));
        TonnetzAnimation map = new TonnetzAnimation("Zigzag", 116);
        for (int i = 0; i < chords.size(); i++) {
            Note high = left.get(i);
            map.addArpeggio(4, chords.get(i), List.of(high.minus(Interval.OCTAVE), high),
                    chords.get(i).notesFrom(high.plus(Interval.OCTAVE), 4), Arpeggio.UP_AND_DOWN);
        }
        return map;
    }

    @Test
    public void testAnArpeggioHasAStaffForEveryHand() {
        TonnetzAnimation map = new TonnetzAnimation("Two chords", 116);
        Chord a = Chord.minor(A);
        Chord e = Chord.major(E);
        map.addArpeggio(4, a, List.of(A.inOctave(2), A.inOctave(3)), a.notesFrom(A.inOctave(4), 4), Arpeggio.UP_AND_DOWN);
        // This left hand goes above the middle of the piano, and it still is the left hand
        map.addArpeggio(4, e, List.of(E.inOctave(3), E.inOctave(4)), e.notesFrom(E.inOctave(4), 4), Arpeggio.UP);

        SheetMusic expected = new SheetMusic("Two chords", 116);
        expected.setKey("Am");
        SheetMusic.Staff right = expected.addStaff(Clef.TREBLE);
        SheetMusic.Staff left = expected.addStaff(Clef.BASS);
        expected.addText(0, "Am");
        expected.addText(4, "E");
        right.addRest(0.5);
        for (String note : "A4 C5 E5 A5 E5 C5 A4".split(" ")) {
            right.add(0.5, note);
        }
        for (String note : "E4 G#4 B4 E5".split(" ")) {
            right.add(1, note);
        }
        left.add(4, "A2", "A3");
        left.add(4, "E3", "E4");
        assertSamePicture(expected, map.sheet(Scale.minor(A)));
    }

    /// Java chooses the notes of the first chord, and you choose those of the second one. The melody is a second voice.
    @Test
    public void testChordsAndAMelody() {
        ChordAnimation music = new ChordAnimation("A song", Scale.major(G), 90);
        music.add(2, Chord.major(C));
        music.add(2, Chord.major(G), List.of(G.inOctave(2), B.inOctave(3), D.inOctave(4)));
        music.addAt(2, 1, D.inOctave(5));
        music.addAt(3, 1, G.inOctave(5));

        SheetMusic expected = new SheetMusic("A song", 90);
        expected.setKey("G");
        SheetMusic.Staff right = expected.addStaff(Clef.TREBLE);
        SheetMusic.Staff left = expected.addStaff(Clef.BASS);
        expected.addText(0, "C");
        expected.addText(2, "G");
        right.addAt(0, 2, "C4", "E4", "G4");
        left.addAt(0, 2, "C3");
        right.addAt(2, 2, "D4");
        left.addAt(2, 2, "G2", "B3");
        right.addAt(2, 1, "D5");
        right.addAt(3, 1, "G5");
        assertSamePicture(expected, music.sheet());
    }

    /// What is on paper is also what you hear.
    @Test
    public void testThePaperHasAllNotesThatSound() {
        TonnetzAnimation map = zigzag();
        SimpleSound sound = OnPaper.sound(map.sheet(Scale.minor(A)));
        assertEquals(32, sound.beats());
        for (double beat = 0.25; beat < 32; beat += 0.5) {
            assertEquals(map.notesAt(beat), sound.notesAt(beat), "beat " + beat);
        }
        OnPaper.picture(map.sheet(Scale.minor(A)), WIDTH);
    }

    /// Sheet music knows all names of notes, also those with two flats.
    @Test
    public void testEveryKindOfChordFitsOnPaper() {
        ChordAnimation music = new ChordAnimation("All", Scale.major(C), 100);
        for (PitchClass root : List.of(C, F_SHARP, B, D_FLAT, A)) {
            for (ChordQuality quality : ChordQuality.values()) {
                music.add(2, new Chord(root, quality));
            }
        }
        OnPaper.picture(music.sheet(), WIDTH);
        assertEquals(music.notesAt(101), OnPaper.sound(music.sheet()).notesAt(101));
    }

    @Test
    public void testYouHearAtOnceThatItDoesntFit() {
        ChordAnimation music = new ChordAnimation("Strange", Scale.major(C), 100);
        music.add(0.3, Chord.major(C));
        music.addScore();
        assertThrows(IllegalArgumentException.class, music::show);
        assertThrows(NullPointerException.class, () -> zigzag().addScore(null));
    }

    /// The windows are below each other, don't overlap, and stay on the screen.
    @Test
    public void testThePlacesOfTheWindows() {
        Dimension animation = new Dimension(1120, 630);
        Dimension score = new Dimension(1100, 520);
        List<Rectangle> screens = new ArrayList<>();
        screens.add(new Rectangle(0, 38, 1440, 820));
        screens.add(new Rectangle(0, 25, 1024, 700));
        screens.add(new Rectangle(1440, 0, 2560, 1400));
        for (Rectangle free : screens) {
            List<Rectangle> places = Score.places(free, animation, score);
            assertTrue(free.contains(places.getFirst()) && free.contains(places.getLast()), places.toString());
            assertEquals(places.getFirst().y + places.getFirst().height, places.getLast().y);
        }
        List<Rectangle> large = Score.places(screens.getLast(), animation, score);
        assertEquals(630, large.getFirst().height);
        assertEquals(520, large.getLast().height);
    }
}
