package jquanta.music.pieces;

import java.util.List;
import jquanta.music.Note;

/// One moment in a voice: a note, a few notes together, or silence.
///
/// @param start when it starts, in beats from the start of the piece
/// @param beats how long it lasts, in beats
/// @param notes the notes that sound together. A rest has none
/// @param held  has it a fermata? Then the players hold it for longer than its length, and everybody waits
public record TimedNotes(double start, double beats, List<Note> notes, boolean held) {

    /// Makes a copy of the notes, so that nobody can change them.
    public TimedNotes {
        notes = List.copyOf(notes);
    }

    /// Is this silence?
    public boolean isRest() {
        return notes.isEmpty();
    }

    /// When it is over, in beats from the start of the piece.
    public double end() {
        return start + beats;
    }
}
