package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jquanta.music.Note;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The homepage plays whole pieces. A browser can't read our abc files, so the notes are in docs/music/pieces.js as well. This test makes
 * sure that both are the same. Did you change a piece, or add one to the homepage? Then write the file again:
 * {@code mvn -pl lib test -Dtest=MusicPageTest -Dwrite=true}
 */
public class MusicPageTest {

    private static final Path PAGE = Path.of("../index.html");
    private static final Path NOTES = Path.of("../docs/music/pieces.js");

    /** One card: the name of the piece, its year, its title and its composer. */
    private static final Pattern CARD = Pattern.compile("<li id=\"[a-z_0-9]+\">\\s*<button [^>]*data-piece=\"([^\"]+)\"(.*?)</li>",
            Pattern.DOTALL);

    @Test
    public void testTheBrowserHasTheSameNotes() throws IOException {
        StringBuilder text = new StringBuilder("// The notes of the pieces on the homepage. MusicPageTest writes this file, so don't change it here\n"
                + "// Every note has five numbers: when it starts, how long it is, its key on the piano, its voice, and 1 if it is held\n"
                + "const PIECES = {\n");
        for (String name : cards().keySet()) {
            text.append(piece(name, Pieces.get(name)));
        }
        text.append("};\n");
        if (Boolean.getBoolean("write")) {
            Files.writeString(NOTES, text);
        }
        assertEquals(text.toString(), Files.readString(NOTES).replace("\r\n", "\n"),
                "Write docs/music/pieces.js again: mvn -pl lib test -Dtest=MusicPageTest -Dwrite=true");
    }

    /** The cards name the right composer and year, from old to new, and every piece is on the line above them. */
    @Test
    public void testTheCards() throws IOException {
        String page = Files.readString(PAGE);
        int before = 0;
        for (var card : cards().entrySet()) {
            Piece piece = Pieces.get(card.getKey());
            assertTrue(card.getValue().contains(piece.year() + ""), card.getKey() + ": the year is " + piece.year());
            if (!piece.composer().equals("Traditional")) {
                assertTrue(card.getValue().contains(piece.composer()), card.getKey() + ": the composer is " + piece.composer());
            }
            assertTrue(piece.year() >= before, card.getKey() + " is older than the piece before it");
            before = piece.year();
            String id = card.getKey().substring(card.getKey().lastIndexOf('/') + 1);
            assertTrue(page.contains("<li id=\"" + id + "\">"), id);
            assertTrue(page.contains("<a href=\"#" + id + "\">"), id + " is not on the line");
        }
    }

    private static Map<String, String> cards() throws IOException {
        Map<String, String> cards = new LinkedHashMap<>();
        Matcher matcher = CARD.matcher(Files.readString(PAGE));
        while (matcher.find()) {
            cards.put(matcher.group(1), matcher.group(2));
        }
        assertFalse(cards.isEmpty());
        return cards;
    }

    private static String piece(String name, Piece piece) {
        List<String> notes = new ArrayList<>();
        List<String> loud = new ArrayList<>();
        for (int voice = 0; voice < piece.voices().size(); voice++) {
            for (TimedNotes moment : piece.voices().get(voice).notes()) {
                for (Note note : moment.notes()) {
                    notes.add(number(moment.start()) + "," + number(moment.beats()) + "," + note.midi() + "," + voice + ","
                            + (moment.held() ? 1 : 0));
                }
            }
            for (LoudnessChange change : piece.voices().get(voice).loudness()) {
                loud.add("[" + voice + "," + number(change.start()) + "," + number(change.beats()) + ",'" + change.to() + "']");
            }
        }
        return "  '" + name + "': { bpm: " + number(piece.beatsPerMinute()) + ", beats: " + number(piece.beats()) + ",\n    loud: ["
                + String.join(",", loud) + "],\n    notes: [" + String.join(",", notes) + "] },\n";
    }

    /** At most three digits after the point, and no more than needed. */
    private static String number(double value) {
        return String.format(Locale.ROOT, "%.3f", value).replaceAll("\\.?0+$", "");
    }
}
