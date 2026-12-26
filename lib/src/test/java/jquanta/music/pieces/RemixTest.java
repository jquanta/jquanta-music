package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RemixTest {

    private static final Piece SAKURA = Pieces.get("folk/traditional/sakura");
    private static final Piece TUNE = Remix.only(SAKURA, "Voice");

    private static String notes(Piece piece, int bar) {
        return piece.bar(piece.voices().getFirst(), bar).stream().map(moment -> moment.notes().toString()).toList().toString();
    }

    private static List<Double> lengths(Piece piece) {
        return piece.voices().getFirst().notes().stream().map(TimedNotes::beats).toList();
    }

    private static List<String> sorted(Piece piece) {
        return piece.voices().getFirst().notes().stream().map(moment -> moment.notes().toString()).sorted().toList();
    }

    @Test
    public void testOnlyStopsAfterTheLastNote() {
        assertEquals(18, SAKURA.bars());
        assertEquals(14, TUNE.bars());
        assertEquals(1, TUNE.voices().size());
        assertEquals(18, Remix.only(SAKURA, "Koto").bars());
        Piece upbeat = Pieces.get("folk/traditional/auld_lang_syne");
        assertEquals(upbeat, Remix.only(upbeat, upbeat.voices().getFirst().name()));
    }

    @Test
    public void testOtherNotes() {
        Piece other = Remix.otherNotes(TUNE, "E F A B C", "E G A B D");
        assertEquals("[[A4], [B4], [D5], [B4]]", notes(other, 3));
        assertEquals("[[E4], [D4], [E4], [G4]]", notes(other, 5));
        assertEquals(lengths(TUNE), lengths(other));
        // The nearest key, also over the border between two octaves
        assertEquals("[[A4], [C5], [C♯5], [C5]]", notes(Remix.otherNotes(TUNE, "B C", "C C#"), 3));
        assertEquals("[[A4], [B♭4], [B4], [B♭4]]", notes(Remix.otherNotes(TUNE, "B C", "Bb B"), 3));
        // Both voices, and the D of the koto stays
        assertEquals("[[D5], [E5], [G5]]", other(13));
    }

    private static String other(int bar) {
        Piece both = Remix.otherNotes(SAKURA, "E F A B C", "E G A B D");
        return both.bar(both.voice("Koto"), bar).stream().map(moment -> moment.notes().toString()).toList().toString();
    }

    @Test
    public void testSameLengths() {
        Piece even = Remix.sameLengths(TUNE);
        assertEquals(List.of(1.0), lengths(even).stream().distinct().toList());
        assertEquals("[[A4], [A4], [B4], [A4]]", notes(even, 1));
        assertEquals(0, even.beats() % 4);
    }

    @Test
    public void testMixedUp() {
        Piece mixed = Remix.mixedUp(TUNE, new Random(1));
        assertEquals(lengths(TUNE), lengths(mixed));
        assertEquals(sorted(TUNE), sorted(mixed));
        assertNotEquals(TUNE.voices(), mixed.voices());
        assertEquals("[]", mixed.bar(mixed.voices().getFirst(), 13).getFirst().notes().toString(), "the rest stays");
    }

    @Test
    public void testBackwards() {
        Piece back = Remix.backwards(TUNE);
        assertEquals("[[E4], [F4], [A4], [B4]]", notes(back, 1));
        assertEquals(TUNE.voices().getFirst().notes(), Remix.backwards(back).voices().getFirst().notes());
        Piece upbeat = Pieces.get("folk/traditional/auld_lang_syne");
        assertEquals(upbeat.voices().getFirst().notes(), Remix.backwards(Remix.backwards(upbeat)).voices().getFirst().notes());
        assertEquals(upbeat.upbeat(), Remix.backwards(Remix.backwards(upbeat)).upbeat());
    }

    @Test
    public void testMistakes() {
        assertEquals("Give every note a new one. Here are 2 old notes and 1 new ones.",
                assertThrows(IllegalArgumentException.class, () -> Remix.otherNotes(TUNE, "E F", "E")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> Remix.otherNotes(TUNE, "E H", "E F"));
        assertEquals("mixedUp needs a piece with one voice, and this one has 2. Choose one first, with Remix.only(piece, \"Voice\").",
                assertThrows(IllegalArgumentException.class, () -> Remix.mixedUp(SAKURA)).getMessage());
        assertThrows(IllegalArgumentException.class, () -> Remix.only(SAKURA, "Flute"));
    }
}
