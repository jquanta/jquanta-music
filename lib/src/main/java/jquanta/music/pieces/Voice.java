package jquanta.music.pieces;

import java.util.List;

/// What one player or one hand does in a piece, from the start to the end.
///
/// @param name  its name, such as "Violin 1"
/// @param notes everything it plays, and its rests. Each one starts when the one before it is over
public record Voice(String name, List<TimedNotes> notes) {

    /// Makes a copy of the notes, so that nobody can change them.
    public Voice {
        notes = List.copyOf(notes);
    }
}
