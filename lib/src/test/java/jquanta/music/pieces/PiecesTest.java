package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import jquanta.music.PitchClass;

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

    /**
     * The theme starts in the viola, then goes to violin 2, to violin 1, and to the wind instruments: every 24 bars. The strings play
     * it an octave higher each time, and the winds play it in all their octaves at once.
     */
    @Test
    public void testBeethovenAllegretto() {
        Piece piece = Pieces.get("classical/beethoven/symphony_7_allegretto");
        assertEquals(96, piece.bars());
        assertEquals(192, piece.beats());
        assertEquals("[High winds, Low winds, Violin 1, Violin 2, Viola, Cello 1, Cello 2]",
                piece.voices().stream().map(Voice::name).toList().toString());
        assertEquals("[E3]", piece.bar(piece.voices().get(4), 1).getFirst().notes().toString());
        assertEquals("[E4]", piece.bar(piece.voices().get(3), 25).getFirst().notes().toString());
        assertEquals("[E5]", piece.bar(piece.voices().get(2), 49).getFirst().notes().toString());
        assertEquals("[E4, E5, E6]", piece.bar(piece.voices().get(0), 73).getFirst().notes().toString());
        assertEquals("[E3, E4]", piece.bar(piece.voices().get(1), 73).getFirst().notes().toString());
    }

    /** From very soft to very loud, and back. The theme is the same in all four rounds, and all voices change together at the end. */
    @Test
    public void testBeethovenAllegrettoGetsLouder() {
        Piece piece = Pieces.get("classical/beethoven/symphony_7_allegretto");
        assertEquals(List.of(
                new LoudnessChange(0, 0, "p"), new LoudnessChange(32, 0, "pp"), new LoudnessChange(48, 0, "p"),
                new LoudnessChange(80, 0, "pp"), new LoudnessChange(96, 32, "f"), new LoudnessChange(132, 12, "ff"),
                new LoudnessChange(176, 14, "p")), piece.voices().get(4).loudness());
        for (Voice voice : piece.voices()) {
            assertEquals(List.of("ff", "p"), voice.loudness().stream().map(LoudnessChange::to).toList()
                    .subList(voice.loudness().size() - 2, voice.loudness().size()), voice.name());
        }
        // Four times the same 24 bars: compare the highest note at the start of each bar, in any octave
        int[] voices = {4, 3, 2, 0};
        for (int round = 0; round < voices.length; round++) {
            for (int bar = 1; bar <= 24; bar++) {
                assertEquals(highest(piece, 2, 48 + bar), highest(piece, voices[round], 24 * round + bar), "round " + round + ", bar " + bar);
            }
        }
    }

    /** The singer has five different notes in 14 bars, and then the koto goes on alone. The plan of the tune is A B B A C. */
    @Test
    public void testSakura() {
        Piece piece = Pieces.get("folk/traditional/sakura");
        assertEquals(18, piece.bars());
        assertEquals(List.of("A", "B", "C", "E", "F"), piece.voice("Voice").notes().stream().flatMap(moment -> moment.notes().stream())
                .map(note -> note.pitchClass().toString()).distinct().sorted().toList());
        assertTrue(piece.bar(piece.voice("Voice"), 15).getFirst().isRest());
        assertEquals(List.of(8.0, 24.0, 8.0, 24.0), Motif.tune(piece, "Voice", 3, 6).placesIn(piece).stream().map(Motif.Place::start)
                .toList());
        assertEquals(List.of(0.0, 40.0, 0.0, 40.0), Motif.tune(piece, "Voice", 1, 2).placesIn(piece).stream().map(Motif.Place::start)
                .toList());
    }

    private static PitchClass highest(Piece piece, int voice, int bar) {
        return piece.bar(piece.voices().get(voice), bar).getFirst().notes().getLast().pitchClass();
    }

    /** The example on the page Add a piece really works. */
    @Test
    public void testTheExampleOnThePage() throws IOException {
        Matcher example = Pattern.compile("```abc\n(.*?)```", Pattern.DOTALL).matcher(Files.readString(Path.of("../docs/add_a_piece.md")));
        assertTrue(example.find());
        assertEquals("Frère Jacques", AbcReader.read(example.group(1)).title());
    }
}
