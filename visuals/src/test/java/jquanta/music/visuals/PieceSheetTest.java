package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jquanta.common.sound.Clef;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.Loudness;
import jquanta.common.sound.OnPaper;
import jquanta.common.sound.SheetMusic;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.AbcReader;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Sheet music doesn't tell what is on it. So these tests write the same music by hand, and compare the two pictures.
public class PieceSheetTest {

    private static final int WIDTH = 1600;

    private static Piece piece(String meter, String tempo, String key, String notes) {
        return AbcReader.read("T:A test\nC:Nobody\nS:This file\n%%year 1800\n%%genre folk\nM:" + meter + "\nL:1/4\nQ:" + tempo
                + "\nK:" + key + "\n" + notes);
    }

    private static int[] pixels(SheetMusic music) {
        BufferedImage image = OnPaper.picture(music, WIDTH);
        return image.getRGB(0, 0, WIDTH, image.getHeight(), null, 0, WIDTH);
    }

    private static void assertSamePicture(SheetMusic expected, SheetMusic actual) {
        assertArrayEquals(pixels(expected), pixels(actual));
    }

    @Test
    public void testBachHasTwoVoicesOnTheLowerStaff() {
        SheetMusic expected = new SheetMusic("Prelude in C major, BWV 846, bar 1", 66);
        SheetMusic.Staff right = expected.addStaff(Clef.TREBLE);
        SheetMusic.Staff left = expected.addStaff(Clef.BASS);
        for (int half = 0; half < 4; half += 2) {
            String[] notes = {"G4", "C5", "E5", "G4", "C5", "E5"};
            for (int i = 0; i < notes.length; i++) {
                right.addAt(half + 0.5 + i * 0.25, 0.25, notes[i]);
            }
            left.addAt(half, 2, "C4");
            left.addAt(half + 0.25, 1.75, "E4");
        }
        expected.noEndLine();
        assertSamePicture(expected, PieceSheet.of(Pieces.get("classical/bach/prelude_in_c"), 1));
    }

    @Test
    public void testBeethovenHasNamesAndHolds() {
        SheetMusic expected = new SheetMusic("Symphony No. 5, the opening, bars 1 to 5", 216);
        expected.setTime(2, 4);
        expected.setKey("Cm");
        String[] names = {"Violin 1", "Violin 2", "Viola", "Cello"};
        Clef[] clefs = {Clef.TREBLE, Clef.TREBLE, Clef.ALTO, Clef.BASS};
        String[] notes = {"G4 Eb4 F4 D4", "G4 Eb4 F4 D4", "G3 Eb3 F3 D3", "G2 Eb2 F2 D2"};
        for (int i = 0; i < 4; i++) {
            SheetMusic.Staff staff = expected.addStaff(names[i], clefs[i]);
            String[] four = notes[i].split(" ");
            staff.addRest(0.5);
            staff.add(0.5, four[0]);
            staff.add(0.5, four[0]);
            staff.add(0.5, four[0]);
            staff.add(2, four[1]);
            staff.hold();
            staff.addRest(0.5);
            staff.add(0.5, four[2]);
            staff.add(0.5, four[2]);
            staff.add(0.5, four[2]);
            staff.add(4, four[3]);
            staff.hold();
        }
        expected.noEndLine();
        assertSamePicture(expected, PieceSheet.of(Pieces.get("classical/beethoven/symphony_5_opening"), 5));
    }

    @Test
    public void testBeatsOfTheMeterBecomeQuarterNotes() {
        // One beat is a half note, and there is an upbeat of half a beat. The last bar is silent, but it is there
        SheetMusic expected = new SheetMusic("A test", 100);
        expected.setTime(2, 2);
        expected.setKey("Em");
        expected.setUpbeat(1);
        expected.add(1, "B3");
        expected.add(3, "F#4");
        expected.add(1, "Eb4");
        expected.addRest(4);
        SheetMusic actual = PieceSheet.of(piece("2/2", "1/2=50", "Em", "B, | F3 _E | z4 |"));
        assertSamePicture(expected, actual);
        assertEquals(9, actual.beats());
    }

    @Test
    public void testANoteKeepsItsName() {
        Piece flat = piece("4/4", "1/4=100", "C", "_A4 |");
        Piece sharp = piece("4/4", "1/4=100", "C", "^G4 |");
        SheetMusic expected = new SheetMusic("A test", 100);
        SheetMusic.Staff staff = expected.addStaff(Clef.TREBLE);
        staff.add(4, "Ab4");
        assertSamePicture(expected, PieceSheet.of(flat));
        assertFalse(Arrays.equals(pixels(expected), pixels(PieceSheet.of(sharp))));
    }

    @Test
    public void testTheFirstBarsStopALongNote() {
        Piece piece = piece("2/4", "1/4=100", "C", "C2 | D2- | D2 | E2 |");
        assertEquals(4, PieceSheet.of(piece, 2).beats());
        assertEquals(List.of(62), OnPaper.sound(PieceSheet.of(piece, 2)).notesAt(3.9));
        assertThrows(IllegalArgumentException.class, () -> PieceSheet.of(piece, 0));
        assertThrows(IllegalArgumentException.class, () -> PieceSheet.of(piece, 5));
    }

    @Test
    public void testTheEndLineIsOnlyAtTheEnd() {
        Piece piece = piece("4/4", "1/4=100", "C", "C4 | D4 |");
        SheetMusic whole = new SheetMusic("A test, bars 1 to 2", 100);
        SheetMusic.Staff staff = whole.addStaff(Clef.TREBLE);
        staff.add(4, "C4");
        staff.add(4, "D4");
        assertSamePicture(whole, PieceSheet.of(piece, 2));
        SheetMusic part = new SheetMusic("A test, bar 1", 100);
        part.addStaff(Clef.TREBLE).add(4, "C4");
        assertFalse(Arrays.equals(pixels(part), pixels(PieceSheet.of(piece, 1))));
        part.noEndLine();
        assertSamePicture(part, PieceSheet.of(piece, 1));
    }

    /// Chopin has a fermata above a rest. Every staff has the sign, and nobody plays for twice as long.
    @Test
    public void testARestWithAFermata() {
        SheetMusic expected = new SheetMusic("A test", 100);
        SheetMusic.Staff high = expected.addStaff("1", Clef.TREBLE);
        high.add(2, "C5");
        high.addRest(2);
        high.hold();
        SheetMusic.Staff low = expected.addStaff("2", Clef.TREBLE);
        low.add(2, "E4");
        low.addRest(2);
        low.hold();
        SheetMusic actual = PieceSheet.of(piece("4/4", "1/4=100", "C", "[V:1] c2 !fermata!z2 |\n[V:2] E2 !fermata!z2 |"));
        assertSamePicture(expected, actual);
    }

    /// Two voices on one staff have the same signs, so they are there once. Times on paper count in quarter notes.
    @Test
    public void testLoudAndSoft() {
        SheetMusic expected = new SheetMusic("A test", 100);
        SheetMusic.Staff staff = expected.addStaff(Clef.TREBLE);
        staff.setLoudness(Loudness.SOFT);
        staff.changeLoudnessAt(4, 4, Loudness.LOUD);
        String[][] notes = {{"C5", "E4"}, {"D5", "F4"}, {"E5", "G4"}};
        for (int bar = 0; bar < notes.length; bar++) {
            staff.addAt(4 * bar, 4, notes[bar][0]);
            staff.addAt(4 * bar, 4, notes[bar][1]);
        }
        SheetMusic actual = PieceSheet.of(piece("4/4", "1/4=100", "C", """
                V:1 name="Piano, high"
                V:2 name="Piano, low"
                [V:1] !p!c4 | !<(!d4 | !<)!!f!e4 |
                [V:2] !p!E4 | !<(!F4 | !<)!!f!G4 |
                """));
        assertSamePicture(expected, actual);
        assertEquals(List.of(49, 49, 49, 49, 96, 96), OnPaper.loudness(OnPaper.sound(actual)));
    }

    /// The Allegretto is still getting louder there, so nothing on paper may come after the last bar.
    @Test
    public void testTheFirstBarsStopALongSign() {
        SheetMusic sheet = PieceSheet.of(Pieces.get("classical/beethoven/symphony_7_allegretto"), 56);
        assertEquals(112, sheet.beats());
        OnPaper.picture(sheet, WIDTH);
    }

    /// Only the first voice on a staff writes rests, so it needs the fermatas above the rests of the others too.
    @Test
    public void testTheFirstVoiceOnAStaffHasAllHeldRests() {
        for (Piece piece : Pieces.all()) {
            Map<String, Voice> first = new HashMap<>();
            for (Voice voice : piece.voices()) {
                List<TimedNotes> inFirst = first.computeIfAbsent(voice.name().replaceAll(",.*", ""), name -> voice).notes();
                for (TimedNotes moment : voice.notes()) {
                    if (moment.isRest() && moment.held()) {
                        assertTrue(inFirst.contains(moment), piece.title() + ", " + voice.name() + ", beat " + moment.start());
                    }
                }
            }
        }
    }

    @Test
    public void testTheFileChoosesTheClef() {
        assertClef(Clef.ALTO, "V:1 clef=alto\nC4 |");
        assertClef(Clef.BASS, "V:1 clef=bass\nc4 |");
        assertClef(Clef.TREBLE, "V:1 clef=treble\nC,4 |");
        // Without a clef, or with one that sheet music doesn't have, the notes choose it
        assertClef(Clef.TREBLE, "C4 |");
        assertClef(Clef.BASS, "C,4 |");
        assertClef(Clef.TREBLE, "V:1 clef=tenor\nC4 |");
        assertClef(Clef.BASS, "V:1 clef=tenor\nC,4 |");
    }

    private static void assertClef(Clef clef, String notes) {
        Piece piece = piece("4/4", "1/4=100", "C", notes);
        SheetMusic expected = new SheetMusic("A test", 100);
        expected.addStaff(clef).add(4, piece.voices().getFirst().notes().getFirst().notes().getFirst().toString());
        assertSamePicture(expected, PieceSheet.of(piece));
    }

    /// Every piece fits on paper, and it sounds the same as [PieceSound], also where everybody waits.
    @Test
    public void testAllPiecesHaveTheSameNotesOnPaper() {
        for (Piece piece : Pieces.all()) {
            SheetMusic sheet = PieceSheet.of(piece);
            OnPaper.picture(sheet, WIDTH);
            double quarters = 4.0 / piece.meter().beatNote();
            SimpleSound sound = OnPaper.sound(sheet);
            SimpleSound expected = PieceSound.of(piece, Instrument.PIANO);
            // A rest at the end counts only in the sheet music
            assertTrue(expected.beats() * quarters < sound.beats() + 1e-6, piece.title());
            assertEquals(piece.beats() * quarters, sheet.beats(), 1e-6, piece.title());
            for (double beat = 0.01; beat * quarters < sound.beats(); beat += 0.0625) {
                assertEquals(expected.notesAt(beat).stream().distinct().sorted().toList(), sound.notesAt(beat * quarters).stream().distinct().sorted().toList(),
                        piece.title() + ", beat " + beat);
            }
            assertEquals(OnPaper.loudness(expected).stream().sorted().toList(), OnPaper.loudness(sound).stream().sorted().toList(), piece.title());
        }
    }
}
