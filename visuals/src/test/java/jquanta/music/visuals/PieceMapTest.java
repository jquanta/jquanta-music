package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

import jquanta.common.sound.Loudness;
import jquanta.common.sound.OnPaper;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.pieces.Voice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PieceMapTest {

    private static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    private static PieceMap map() {
        PieceMap map = new PieceMap(ALLEGRETTO);
        map.markTune("Viola", 1, 24);
        return map;
    }

    @Test
    public void testWithoutChangesItSoundsLikeThePiece() {
        SimpleSound sound = map().soundFrom(0);
        assertEquals(ALLEGRETTO.beats(), sound.beats());
        assertEquals(OnPaper.loudness(PieceSound.of(ALLEGRETTO, jquanta.common.sound.Instrument.STRINGS)),
                OnPaper.loudness(sound));
    }

    @Test
    public void testFromTheMiddle() {
        // Bar 25 starts at beat 48. The violin has the tune, on E4
        PieceMap map = map();
        map.playOnlyMarked();
        SimpleSound sound = map.soundFrom(48);
        assertEquals(ALLEGRETTO.beats() - 48, sound.beats());
        assertEquals(List.of(64), sound.notesAt(0.1));
        // In the middle of the first note, you hear only the rest of it
        assertEquals(List.of(64), map.soundFrom(48.5).notesAt(0.1));
    }

    @Test
    public void testTakeSomethingAway() {
        PieceMap without = map();
        without.playWithoutMarked();
        assertEquals(List.of(45, 48), without.soundFrom(0).notesAt(0.1));
        PieceMap muted = map();
        muted.mute("Cello 1", "Cello 2");
        assertEquals(List.of(52), muted.soundFrom(0).notesAt(0.1));
        PieceMap one = map();
        one.playOnly("Cello 2");
        assertEquals(List.of(45), one.soundFrom(0).notesAt(0.1));
        // Silence lasts just as long
        PieceMap silence = map();
        silence.playOnly();
        assertEquals(List.of(), silence.soundFrom(0).notesAt(0.1));
        assertEquals(ALLEGRETTO.beats(), silence.soundFrom(0).beats());
    }

    @Test
    public void testOneLoudness() {
        PieceMap map = map();
        map.setOneLoudness(Loudness.SOFT);
        assertEquals(List.of(49), OnPaper.loudness(map.soundFrom(0)).stream().distinct().toList());
    }

    @Test
    public void testMistakes() {
        assertThrows(IllegalStateException.class, () -> new PieceMap(ALLEGRETTO).playOnlyMarked());
        assertThrows(IllegalArgumentException.class, () -> map().mute("Trumpet"));
        assertThrows(IllegalArgumentException.class, () -> map().startAtBar(97));
        assertThrows(IllegalArgumentException.class, () -> map().startAtBar(0));
    }

    @Test
    public void testClickANameOrABar() {
        MapPicture picture = map().picture(1120, 620);
        assertEquals(OptionalInt.of(0), picture.voiceAt(60, 60));
        assertEquals(OptionalInt.of(6), picture.voiceAt(60, 430));
        assertEquals(OptionalInt.empty(), picture.voiceAt(60, 500));
        assertEquals(OptionalInt.empty(), picture.voiceAt(200, 60));
        // Half of the piece is the start of bar 49
        assertEquals(OptionalDouble.of(96), picture.beatAt(132 + (1120 - 132 - 22) / 2 + 2, 300));
        assertEquals(OptionalDouble.empty(), picture.beatAt(60, 300));
    }

    @Test
    public void testAnUpbeatIsBarZero() {
        Piece prelude = Pieces.get("classical/chopin/prelude_e_minor");
        assertEquals(0, MapPicture.barAt(prelude, 0));
        assertEquals(1, MapPicture.barAt(prelude, prelude.upbeat()));
        assertEquals(prelude.bars(), MapPicture.barAt(prelude, prelude.beats()));
    }

    /// Every piece that comes with the library fits, in both pictures, and also in a small window.
    @Test
    public void testDrawEveryPiece() {
        for (Piece piece : Pieces.all()) {
            for (int width : new int[] {1120, 420}) {
                PieceMap rows = new PieceMap(piece);
                PieceMap height = new PieceMap(piece);
                height.showByHeight();
                assertNotEquals(-1, draw(rows, width, 0));
                assertNotEquals(-1, draw(height, width, piece.beats()));
            }
        }
    }

    private static int draw(PieceMap map, int width, double beat) {
        BufferedImage image = new BufferedImage(width, width / 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        map.picture(width, width / 2).draw(g, beat);
        g.dispose();
        return image.getRGB(2, 2);
    }

    @Test
    public void testDuringAFermataTheMapWaits() {
        Piece prelude = Pieces.get("classical/bach/prelude_in_c");
        Waits waits = Waits.of(prelude);
        assertEquals(136, waits.written(136));
        assertEquals(140, waits.written(140));
        // The last chord is 4 beats on paper, and 8 beats long
        assertEquals(140, waits.written(144));
        for (Voice voice : Pieces.get("classical/chopin/prelude_e_minor").voices()) {
            Waits chopin = Waits.of(Pieces.get("classical/chopin/prelude_e_minor"));
            voice.notes().forEach(moment -> assertEquals(moment.start(), chopin.written(chopin.sounding(moment.start())), 1e-9));
        }
    }
}
