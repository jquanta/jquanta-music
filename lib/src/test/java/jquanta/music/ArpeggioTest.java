package jquanta.music;

import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.music.PitchClass.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArpeggioTest {

    private static final List<Note> A_MINOR = Chord.minor(A).notesFrom(A.inOctave(4), 4);

    @Test
    public void testTheOrder() {
        assertEquals("[A4, C5, E5, A5]", Arpeggio.UP.order(A_MINOR).toString());
        assertEquals("[A5, E5, C5, A4]", Arpeggio.DOWN.order(A_MINOR).toString());
        assertEquals("[A4, C5, E5, A5, E5, C5, A4]", Arpeggio.UP_AND_DOWN.order(A_MINOR).toString());
        assertEquals("[A5, E5, C5, A4, C5, E5, A5]", Arpeggio.DOWN_AND_UP.order(A_MINOR).toString());
    }

    @Test
    public void testOneNoteAndNoNotes() {
        for (Arpeggio arpeggio : Arpeggio.values()) {
            assertEquals(List.of(Note.A4), arpeggio.order(List.of(Note.A4)));
            assertEquals(List.of(), arpeggio.order(List.of()));
        }
    }
}
