package jquanta.music.exercises.level3;

import java.util.List;

import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;

/** The assignment is in exercises/docs/level-3/4_song_machine/song_machine.md. */
public class SongMachine {

    /** Eight folk songs. Every song has one voice, that never plays two notes together. */
    static final List<Piece> SONGS = Pieces.byGenre().get("folk");

    public static void main(String[] args) {
        // Your program starts here
    }
}
