package jquanta.music.exercises.level3;

import java.util.List;
import java.util.stream.Stream;

import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;

/** The assignment is in exercises/docs/level-3/4_song_machine/song_machine.md. */
public class SongMachine {

    /** Eight folk songs. Every song has one voice, that never plays two notes together. */
    static final List<Piece> SONGS = Stream.of("au_clair_de_la_lune", "auld_lang_syne", "farmer_in_the_dell",
            "frere_jacques", "lightly_row", "loch_lomond", "twinkle", "yankee_doodle")
            .map(name -> Pieces.get("folk/traditional/" + name)).toList();

    public static void main(String[] args) {
        // Your program starts here
    }
}
