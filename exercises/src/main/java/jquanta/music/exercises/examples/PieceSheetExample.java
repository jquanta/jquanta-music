package jquanta.music.exercises.examples;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SheetMusic;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import jquanta.music.visuals.PieceSheet;

/// Shows a whole piece as sheet music, and plays it: the opening of the Allegretto from Beethoven's Seventh Symphony.
///
/// It begins very softly, with only the low strings. The second violins join in bar 25, the first violins in bar 49,
/// and the wind instruments in bar 65. From bar 73, everybody plays as loud as they can.
public class PieceSheetExample {

    static final Piece PIECE = Pieces.get("classical/beethoven/symphony_7_allegretto");

    public static void main(String[] args) {
        System.out.println("You can also choose one of these: " + Pieces.names());
        create().show();
    }

    static SheetMusic create() {
        // Only the first 8 bars? Then write PieceSheet.of(PIECE, 8)
        SheetMusic sheet = PieceSheet.of(PIECE);
        sheet.setInstrument(Instrument.STRINGS);
        return sheet;
    }
}
