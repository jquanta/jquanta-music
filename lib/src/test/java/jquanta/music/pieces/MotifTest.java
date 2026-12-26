package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MotifTest {

    private static final Piece ALLEGRETTO = Pieces.get("classical/beethoven/symphony_7_allegretto");

    private static final Piece SMALL = AbcReader.read("""
            T:A test
            C:Nobody
            S:This file
            %%year 1800
            %%genre folk
            M:4/4
            L:1/4
            Q:1/4=100
            K:C
            [V:1] C D E z | G A B z | [Gc][Ad][Be] z | C D _E z |
            [V:2] z4 | C, C, C, z | z4 | F, G, A, z |
            """);

    private static List<String> places(Motif motif, Piece piece) {
        return motif.placesIn(piece).stream().map(place -> place.voice() + " " + place.start() + " " + place.beats()).toList();
    }

    @Test
    public void testATuneCanStartOnAnotherNoteAndInAChord() {
        // Bar 4 has E flat instead of E, so that is another tune
        assertEquals(List.of("1 0.0 3.0", "1 4.0 3.0", "1 8.0 3.0", "2 12.0 3.0"), places(Motif.tune(SMALL, "1", 1, 1), SMALL));
    }

    @Test
    public void testForARhythmTheHeightDoesNotMatter() {
        assertEquals(List.of("1 0.0 3.0", "1 4.0 3.0", "1 8.0 3.0", "1 12.0 3.0", "2 4.0 3.0", "2 12.0 3.0"),
                places(Motif.rhythm(SMALL, "2", 2, 2), SMALL));
    }

    @Test
    public void testTheTuneOfTheAllegrettoGoesUpInEveryRound() {
        assertEquals(List.of("High winds 144.0 47.0", "Low winds 144.0 47.0", "Violin 1 96.0 47.0", "Violin 2 48.0 47.0",
                "Viola 0.0 47.0"), places(Motif.tune(ALLEGRETTO, "Viola", 1, 24), ALLEGRETTO));
    }

    @Test
    public void testAPlaceHasTheNotesThatStartInIt() {
        Motif.Place place = new Motif.Place("Viola", 4, 2);
        assertTrue(place.has(4));
        assertTrue(place.has(5.5));
        assertFalse(place.has(3.5));
        assertFalse(place.has(6));
    }

    @Test
    public void testWhatDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> Motif.tune(ALLEGRETTO, "Violin 1", 1, 8), "It is silent there");
        assertThrows(IllegalArgumentException.class, () -> Motif.tune(ALLEGRETTO, "Viola", 0, 8));
        assertThrows(IllegalArgumentException.class, () -> Motif.tune(ALLEGRETTO, "Viola", 90, 97));
        var e = assertThrows(IllegalArgumentException.class, () -> Motif.rhythm(ALLEGRETTO, "Trumpet", 1, 8));
        assertEquals("There is no voice with the name \"Trumpet\". Choose one of High winds, Low winds, Violin 1, Violin 2, "
                + "Viola, Cello 1, Cello 2.", e.getMessage());
    }
}
