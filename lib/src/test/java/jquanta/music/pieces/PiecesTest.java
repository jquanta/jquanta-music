package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PiecesTest {

    private static final Path FOLDER = Path.of("src/main/resources/jquanta/music/pieces");

    /** You added a file, or renamed one? Then list.txt needs its name. */
    @Test
    public void testTheListHasEveryFile() throws IOException {
        try (Stream<Path> files = Files.walk(FOLDER)) {
            List<String> found = files.filter(Files::isRegularFile).map(p -> FOLDER.relativize(p).toString().replace('\\', '/'))
                    .filter(name -> !name.equals("list.txt")).sorted().toList();
            assertEquals(found, Pieces.names().stream().map(name -> name + ".abc").sorted().toList());
        }
    }

    /** Reads every file, so a mistake in one of them makes the build fail. */
    @Test
    public void testEveryPiece() throws IOException {
        for (String name : Pieces.names()) {
            Piece piece = Pieces.get(name);
            assertEquals(name.split("/")[0], piece.genre(), name + ": the first folder is the genre");
            assertEquals(3, name.split("/").length, name + ": use the folders genre/composer");
            assertTrue(name.matches("[a-z0-9_/]+"), name + ": use small letters");
            assertTrue(piece.beatsPerMinute() >= 10 && piece.beatsPerMinute() <= 500, name + ": the tempo");
            String text = Files.readString(FOLDER.resolve(name + ".abc"));
            assertTrue(text.contains("\nZ:"), name + ": the line Z: tells who typed it");
        }
    }

    @Test
    public void testGroups() {
        assertEquals(Pieces.names().size(), Pieces.all().size());
        assertTrue(Pieces.byComposer().get("Johann Sebastian Bach").contains(Pieces.get("classical/bach/prelude_in_c")));
        assertTrue(Pieces.byGenre().get("classical").contains(Pieces.get("classical/bach/prelude_in_c")));
    }

    @Test
    public void testUnknownPiece() {
        String message = assertThrows(IllegalArgumentException.class, () -> Pieces.get("rock/nobody/nothing")).getMessage();
        assertTrue(message.contains("There is no piece rock/nobody/nothing. Choose one of "), message);
    }

    @Test
    public void testBachPrelude() {
        Piece piece = Pieces.get("classical/bach/prelude_in_c");
        assertEquals(35, piece.bars());
        assertEquals(140, piece.beats());
        assertEquals(1722, piece.year());
        assertEquals("[C4]", piece.bar(piece.voices().getLast(), 1).getFirst().notes().toString());
    }

    /** The theme starts in the viola, then goes to violin 2, and then to violin 1: each time an octave higher. */
    @Test
    public void testBeethovenAllegretto() {
        Piece piece = Pieces.get("classical/beethoven/symphony_7_allegretto");
        assertEquals(72, piece.bars());
        assertEquals(144, piece.beats());
        assertEquals(5, piece.voices().size());
        assertEquals("[E3]", piece.bar(piece.voices().get(2), 1).getFirst().notes().toString());
        assertEquals("[E4]", piece.bar(piece.voices().get(1), 25).getFirst().notes().toString());
        assertEquals("[E5]", piece.bar(piece.voices().get(0), 49).getFirst().notes().toString());
    }

    /** The example on the page Add a piece really works. */
    @Test
    public void testTheExampleOnThePage() throws IOException {
        Matcher example = Pattern.compile("```abc\n(.*?)```", Pattern.DOTALL).matcher(Files.readString(Path.of("../docs/add_a_piece.md")));
        assertTrue(example.find());
        assertEquals("Frère Jacques", AbcReader.read(example.group(1)).title());
    }
}
