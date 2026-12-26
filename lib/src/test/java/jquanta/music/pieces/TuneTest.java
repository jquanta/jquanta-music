package jquanta.music.pieces;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TuneTest {

    private static Tune tune() {
        Tune tune = new Tune("My tune", 80);
        tune.setNotes("E F A B C");
        tune.addPart("A", "A A B2 | A A B2");
        tune.addPart("B", "A B c B | A B/A/ F2 | E C E F | E E/C/ B,2 |");
        tune.addPart("C", "z E F2 | B/A/ F E2");
        tune.setPlan("ABBAC");
        return tune;
    }

    private static String message(Executable part) {
        return assertThrows(IllegalArgumentException.class, part).getMessage();
    }

    /** The plan of Sakura gives exactly the tune of Sakura. */
    @Test
    public void testThePlan() {
        Piece sakura = Remix.only(Pieces.get("folk/traditional/sakura"), "Voice");
        Piece piece = tune().piece();
        assertEquals(sakura.voices().getFirst().notes(), piece.voices().getFirst().notes());
        assertEquals("My tune", piece.title());
        assertEquals(80, piece.beatsPerMinute());
    }

    @Test
    public void testWithoutAPlanEveryPartIsThereOnce() {
        Tune tune = new Tune("Short", 100);
        tune.addPart("A", "C4");
        tune.addPart("B", "^F4 | z4");
        assertEquals(3, tune.piece().bars());
    }

    @Test
    public void testMistakes() {
        assertEquals("Part D has the note G. You chose only E F A B C.", message(() -> {
            Tune tune = tune();
            tune.addPart("D", "G4");
            tune.piece();
        }));
        assertEquals("Your plan has the letter X, and there is no part with that name. You have A, B, C.", message(() -> {
            Tune tune = tune();
            tune.setPlan("AX");
            tune.piece();
        }));
        assertEquals("Part D: bar 1 has 3 beats, and 4/4 needs 4.", message(() -> tune().addPart("D", "A A A | A4")));
        assertEquals("Part D: bar 2 has 5 beats, and 4/4 needs 4.", message(() -> tune().addPart("D", "A4 | A4 A")));
        assertEquals("Part D: every bar needs 4 beats, and the first one has fewer.", message(() -> tune().addPart("D", "A | A A A")));
        assertTrue(message(() -> tune().addPart("D", "A4 | A H2 A")).startsWith("Part D: this reader doesn't know H2"));
        assertThrows(IllegalArgumentException.class, () -> tune().addPart("D", ""));
        assertThrows(IllegalArgumentException.class, () -> tune().addPart("D", "A4\nK:G"));
        assertThrows(IllegalArgumentException.class, () -> tune().addPart("D", "V:2 A4"));
        assertThrows(IllegalArgumentException.class, () -> tune().addPart("d", "A4"));
        assertThrows(IllegalArgumentException.class, () -> tune().setPlan(""));
        assertThrows(IllegalArgumentException.class, () -> tune().setNotes("E F H"));
        assertThrows(IllegalArgumentException.class, () -> new Tune("Empty", 100).piece());
        assertThrows(IllegalArgumentException.class, () -> new Tune("Fast", 1000));
    }
}
