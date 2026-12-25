package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.util.List;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.AbcReader;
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
}
