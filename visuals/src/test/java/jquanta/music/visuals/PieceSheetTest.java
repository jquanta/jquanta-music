package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import jquanta.common.sound.Clef;
import jquanta.common.sound.Instrument;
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
        String[] notes = {"G4 Eb4 F4 D4", "G4 Eb4 F4 D4", "G3 Eb3 F3 D3", "G2 Eb2 F2 D2"};
        for (int i = 0; i < 4; i++) {
            SheetMusic.Staff staff = expected.addStaff(names[i], i < 3 ? Clef.TREBLE : Clef.BASS);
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

    /// Chopin has a fermata above a rest. Sheet music can't wait there, so it says "hold", and only once.
    @Test
    public void testARestWithAFermata() {
        SheetMusic expected = new SheetMusic("A test", 100);
        SheetMusic.Staff high = expected.addStaff("1", Clef.TREBLE);
        high.add(2, "C5");
        high.addRest(2);
        SheetMusic.Staff low = expected.addStaff("2", Clef.TREBLE);
        low.add(2, "E4");
        low.addRest(2);
        expected.addText(2, "hold");
        SheetMusic actual = PieceSheet.of(piece("4/4", "1/4=100", "C", "[V:1] c2 !fermata!z2 |\n[V:2] E2 !fermata!z2 |"));
        assertSamePicture(expected, actual);
    }

    /// The same notes, but nobody waits at a rest.
    private static Piece withoutHeldRests(Piece piece) {
        List<Voice> voices = piece.voices().stream().map(voice -> new Voice(voice.name(), voice.notes().stream()
                .map(n -> new TimedNotes(n.start(), n.beats(), n.notes(), n.held() && !n.isRest())).toList())).toList();
        return new Piece(piece.title(), piece.composer(), piece.year(), piece.genre(), piece.source(), piece.beatsPerMinute(),
                piece.meter(), piece.key(), piece.upbeat(), voices);
    }

    /// Every piece fits on paper, and it sounds the same as [PieceSound], also where everybody waits.
    @Test
    public void testAllPiecesHaveTheSameNotesOnPaper() {
        for (Piece piece : Pieces.all()) {
            SheetMusic sheet = PieceSheet.of(piece);
            OnPaper.picture(sheet, WIDTH);
            double quarters = 4.0 / piece.meter().beatNote();
            SimpleSound sound = OnPaper.sound(sheet);
            SimpleSound expected = PieceSound.of(withoutHeldRests(piece), Instrument.PIANO);
            // A rest at the end counts only in the sheet music
            assertTrue(expected.beats() * quarters < sound.beats() + 1e-6, piece.title());
            assertEquals(piece.beats() * quarters, sheet.beats(), 1e-6, piece.title());
            for (double beat = 0.01; beat * quarters < sound.beats(); beat += 0.0625) {
                assertEquals(expected.notesAt(beat).stream().distinct().sorted().toList(), sound.notesAt(beat * quarters).stream().distinct().sorted().toList(),
                        piece.title() + ", beat " + beat);
            }
        }
    }
}
