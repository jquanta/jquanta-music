package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.OnPaper;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.AbcReader;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PieceSoundTest {

    @Test
    public void testAllVoicesSoundTogether() {
        SimpleSound sound = PieceSound.of(Pieces.get("classical/bach/prelude_in_c"), Instrument.PIANO);
        // The last chord has a fermata, so it lasts 8 beats instead of 4
        assertEquals(144, sound.beats());
        assertEquals(List.of(60), sound.notesAt(0.1));
        assertEquals(List.of(60, 64, 67), sound.notesAt(0.6));
        assertEquals(List.of(36, 48, 64, 67, 72), sound.notesAt(143));
    }

    @Test
    public void testEverybodyWaitsForAFermata() {
        SimpleSound sound = PieceSound.of(AbcReader.read("""
                T:A test
                C:Nobody
                S:This file
                %%year 1800
                %%genre folk
                M:4/4
                L:1/4
                Q:1/4=100
                K:C
                [V:1] C2 !fermata!D2 | E4 |
                [V:2] G,4 | z2 C2 |
                """), Instrument.PIANO);
        assertEquals(10, sound.beats());
        assertEquals(List.of(55, 62), sound.notesAt(5.5));
        assertEquals(List.of(64), sound.notesAt(6.5));
        assertEquals(List.of(60, 64), sound.notesAt(8.5));
    }

    @Test
    public void testLoudAndSoft() {
        Piece piece = AbcReader.read("""
                T:A test
                C:Nobody
                S:This file
                %%year 1800
                %%genre folk
                M:4/4
                L:1/4
                Q:1/4=100
                K:C
                C !p!C !<(!C C | C !<)!!f!C C !pp!C |
                """);
        // It gets louder from beat 2 to beat 5: from 49 to 96, so by about 16 for each beat
        assertEquals(List.of(80, 49, 49, 65, 80, 96, 96, 33), OnPaper.loudness(PieceSound.of(piece, Instrument.PIANO)));
    }

    /// In bar 23 of Chopin's prelude, the fermata is above a rest. The silence is twice as long then.
    @Test
    public void testAFermataAboveARest() {
        SimpleSound sound = PieceSound.of(Pieces.get("classical/chopin/prelude_e_minor"), Instrument.PIANO);
        // The upbeat has half a beat, and 22 bars have 2 beats each
        assertEquals(List.of(46, 48, 55, 64), sound.notesAt(45.4).stream().sorted().toList());
        assertEquals(List.of(), sound.notesAt(45.6));
        assertEquals(List.of(), sound.notesAt(47.4));
        assertEquals(List.of(35, 47, 52, 54, 59, 64), sound.notesAt(47.6).stream().sorted().toList());
    }
}
