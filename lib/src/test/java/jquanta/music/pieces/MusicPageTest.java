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

    /** A row in the history of music: the name of its period, and the rest of the row. */
    private static final Pattern ROW = Pattern.compile("(?=<li [^>]*--from[^>]*><a class=\"open\" href=\"#([a-z_]+)\">)(<li .*?</li>)");

    /** What you see when you click a row. */
    private static final Pattern PERIOD = Pattern.compile("<section class=\"era[^\"]*\" id=\"([a-z_]+)\"(.*?)</section>", Pattern.DOTALL);

    private static final Pattern YEARS = Pattern.compile("--from: (\\d+); --to: (\\d+)");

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

    /** The cards name the right composer and year, and every piece has a dot, in the row of its period and at its own year. */
    @Test
    public void testTheCards() throws IOException {
        Map<String, String> periods = find(PERIOD);
        Map<String, String> rows = find(ROW);
        for (var card : cards().entrySet()) {
            Piece piece = Pieces.get(card.getKey());
            assertTrue(card.getValue().contains(piece.year() + ""), card.getKey() + ": the year is " + piece.year());
            if (!piece.composer().equals("Traditional")) {
                assertTrue(card.getValue().contains(piece.composer()), card.getKey() + ": the composer is " + piece.composer());
            }
            String id = card.getKey().substring(card.getKey().lastIndexOf('/') + 1);
            String period = periods.keySet().stream().filter(p -> periods.get(p).contains("<li id=\"" + id + "\">")).findFirst()
                    .orElseThrow(() -> new AssertionError(id + " is not in a period"));
            assertTrue(Pattern.compile("href=\"#" + id + "\" style=\"--year: " + piece.year() + "\"").matcher(rows.get(period)).find(),
                    id + " has no dot at " + piece.year() + " in the row " + period);
            Matcher years = YEARS.matcher(rows.get(period));
            assertTrue(years.find(), period);
            assertTrue(Integer.parseInt(years.group(1)) <= piece.year() && piece.year() <= Integer.parseInt(years.group(2)),
                    id + " is outside the years of " + period);
        }
    }

    /** Every row opens a period with the same title, the rows go from old to new, and every period tells why it is there. */
    @Test
    public void testThePeriods() throws IOException {
        Map<String, String> periods = find(PERIOD);
        Map<String, String> rows = find(ROW);
        assertEquals(List.copyOf(rows.keySet()), List.copyOf(periods.keySet()));
        int before = 0;
        for (var row : rows.entrySet()) {
            String period = periods.get(row.getKey());
            Matcher title = Pattern.compile("<strong>([^<]+)</strong>").matcher(row.getValue());
            assertTrue(title.find(), row.getKey());
            assertTrue(period.contains("<h3>" + title.group(1) + "</h3>"), row.getKey());
            assertTrue(period.contains("<strong>Why "), row.getKey() + " doesn't tell why it is there");
            Matcher years = YEARS.matcher(row.getValue());
            assertTrue(years.find(), row.getKey());
            // The last row is about other places, and has no period of its own
            if (!row.getKey().equals("other_places")) {
                assertTrue(Integer.parseInt(years.group(1)) > before, row.getKey() + " begins before the row above it");
                before = Integer.parseInt(years.group(1));
            }
        }
    }

    private static Map<String, String> cards() throws IOException {
        return find(CARD);
    }

    /** What the pattern finds on the homepage: its first group, with its second group. */
    private static Map<String, String> find(Pattern pattern) throws IOException {
        Map<String, String> found = new LinkedHashMap<>();
        Matcher matcher = pattern.matcher(Files.readString(PAGE));
        while (matcher.find()) {
            found.put(matcher.group(1), matcher.group(2));
        }
        assertFalse(found.isEmpty());
        return found;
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
