package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AbcReaderTest {

    private static final String START = """
            X:1
            T:A test
            C:Nobody
            S:This file
            %%year 1800
            %%genre folk
            M:4/4
            L:1/4
            Q:1/4=100
            """;

    private static Piece read(String key, String notes) {
        return AbcReader.read(START + "K:" + key + "\n" + notes);
    }

    /** All notes as numbers, and a rest as z: "60 64+67 z". */
    private static String numbers(Voice voice) {
        return voice.notes().stream().map(n -> n.isRest() ? "z" : n.notes().stream().map(Note::midi).map(String::valueOf)
                .collect(Collectors.joining("+"))).collect(Collectors.joining(" "));
    }

    private static String numbers(String key, String notes) {
        return numbers(read(key, notes).voices().getFirst());
    }

    private static List<Double> lengths(String notes) {
        return read("C", notes).voices().getFirst().notes().stream().map(TimedNotes::beats).toList();
    }

    private static String mistake(String abc) {
        return assertThrows(IllegalArgumentException.class, () -> AbcReader.read(abc)).getMessage();
    }

    @Test
    public void testHeader() {
        Piece piece = read("Gm", "GABc|");
        assertEquals("A test", piece.title());
        assertEquals("Nobody", piece.composer());
        assertEquals("This file", piece.source());
        assertEquals(1800, piece.year());
        assertEquals("folk", piece.genre());
        assertEquals("4/4", piece.meter().toString());
        assertEquals(100, piece.beatsPerMinute());
        assertEquals(Scale.minor(PitchClass.G), piece.key());
        assertEquals(1, piece.bars());
        assertEquals(4, piece.beats());
    }

    /** One beat is the lower number of the meter, also when the tempo counts other notes. */
    @Test
    public void testTempoCountsBeatsOfTheMeter() {
        assertEquals(216, AbcReader.read(START.replace("4/4", "2/4").replace("1/4=100", "1/2=108") + "K:C\nCD|").beatsPerMinute());
        assertEquals(180, AbcReader.read(START.replace("4/4", "3/8").replace("1/4=100", "3/8=60") + "K:C\nC3/2|").beatsPerMinute());
        assertEquals("2/2", AbcReader.read(START.replace("4/4", "C|") + "K:C\nC4|").meter().toString());
    }

    @Test
    public void testOctaves() {
        assertEquals("36 48 60 72 84 96", numbers("C", "C,, C, C c | c' c'' z2 |").replace(" z", ""));
    }

    @Test
    public void testTheKeyChangesTheNotes() {
        Map.of("C", "60 62 64 65 67 69 71 72", "D", "61 62 64 66 67 69 71 73", "Bb", "60 62 63 65 67 69 70 72",
                "Em", "60 62 64 66 67 69 71 72", "C minor", "60 62 63 65 67 68 70 72", "F#m", "61 62 64 66 68 69 71 73")
                .forEach((key, expected) -> assertEquals(expected, numbers(key, "CDEF|GABc|"), key));
    }

    @Test
    public void testASignCountsUntilTheBarLine() {
        assertEquals("66 66 65 65 65 65 65 66", numbers("C", "^F F =F F | F F F ^F |"));
        assertEquals("66 65 65 66 66 66 66 66", numbers("G", "F =F F ^F | F F F F |"));
        assertEquals("58 57 62 68", numbers("C", "_B, __B, ^^C ^G |"));
    }

    /** Programs don't agree about this one, so the reader asks for a sign. */
    @Test
    public void testASignInAnotherOctaveIsNeeded() {
        assertEquals("66 78 66 77", numbers("C", "^F ^f F =f |"));
        assertTrue(mistake(START + "K:C\n^F f F f |").contains("Line 11: an F in another octave"));
    }

    @Test
    public void testLengthsAndRests() {
        assertEquals(List.of(2.0, 0.5, 0.5, 0.25, 0.75), lengths("C2 C/ C/2 z// C3/4 |"));
        assertEquals("60 z 60", numbers("C", "C z2 C | "));
        assertEquals(List.of(4.0, 4.0, 4.0), lengths("Z2 | c4 |"));
    }

    @Test
    public void testChordsAndTies() {
        assertEquals("60+64+67 60+64+67 z", numbers("C", "[CEG]2 [CEG] z |"));
        Voice tied = read("C", "C3 ^F- | ^F2 F2 |").voices().getFirst();
        assertEquals("60 66 66", numbers(tied));
        assertEquals(new TimedNotes(3, 3, List.of(new Note(PitchClass.F_SHARP, 4)), false), tied.notes().get(1));
        assertTrue(mistake(START + "K:C\nC3 ^F- | F2 F2 |").contains("a tie joins equal notes"));
    }

    @Test
    public void testTriplets() {
        List<Double> lengths = lengths("(3ABc C2 |");
        assertEquals(4, lengths.size());
        assertEquals(2.0 / 3, lengths.getFirst(), 1e-12);
        assertEquals(2.0, lengths.getLast());
        assertEquals(2.0, read("C", "(3ABc C2 |").voices().getFirst().notes().getLast().start());
    }

    @Test
    public void testVoicesAndFermata() {
        Piece piece = read("C", """
                V:1 name="High"
                V:2 clef=bass
                [V:1] c4 | !fermata!e4 |]
                [V:2] C,2 G,2 | C,4 |]
                """);
        assertEquals(List.of("High", "2"), piece.voices().stream().map(Voice::name).toList());
        assertEquals("72 76", numbers(piece.voices().getFirst()));
        assertEquals("48 55 48", numbers(piece.voices().getLast()));
        assertTrue(piece.voices().getFirst().notes().getLast().held());
        assertFalse(piece.voices().getLast().notes().getLast().held());
        assertEquals("[48]", piece.bar(piece.voices().getLast(), 2).stream()
                .map(n -> n.notes().getFirst().midi()).toList().toString());
    }

    @Test
    public void testLoudAndSoft() {
        assertEquals(List.of(), read("C", "C4 |").voices().getFirst().loudness());
        assertEquals(List.of(new LoudnessChange(0, 0, "p"), new LoudnessChange(4, 4, "ff"), new LoudnessChange(9, 2, "pp")),
                read("C", "!p!C4 | !<(!D4 | !<)!!ff!E !>(!z2 !>)!!pp!F |").voices().getFirst().loudness());
        // The long names, a sign before a chord, and the start of the next change at the end of the last one
        assertEquals(List.of(new LoudnessChange(0, 2, "f"), new LoudnessChange(2, 1, "mp")),
                read("C", "!crescendo(!C2 !diminuendo(!!f!!crescendo)![CE] !diminuendo)!!mp!C |").voices().getFirst().loudness());
        // Every voice has its own signs
        assertEquals(List.of(1, 0), read("C", "[V:1] !mf!C4 |\n[V:2] C4 |").voices().stream().map(v -> v.loudness().size()).toList());
    }

    @Test
    public void testAVoiceKeepsTheClefOfTheFile() {
        Piece piece = read("C", """
                V:1 clef=alto name="Viola"
                V:2 name="Not clef=bass"
                V:3 name="Cello" clef=tenor
                [V:1] C4 |
                [V:2] C4 |
                [V:3] C4 |
                """);
        assertEquals(List.of("alto", "", "tenor"), piece.voices().stream().map(Voice::clef).toList());
        assertEquals(List.of("Viola", "Not clef=bass", "Cello"), piece.voices().stream().map(Voice::name).toList());
        assertEquals("", read("C", "C4 |").voices().getFirst().clef());
    }

    @Test
    public void testUpbeat() {
        Piece piece = read("C", "G | c2 e2 | c3 |]");
        assertEquals(1, piece.upbeat());
        assertEquals(2, piece.bars());
        assertEquals(1, piece.bar(piece.voices().getFirst(), 0).size());
        assertEquals(2, piece.bar(piece.voices().getFirst(), 1).size());
        assertEquals(1, piece.bar(piece.voices().getFirst(), 2).size());
    }

    @Test
    public void testCommentsAndOtherInformationAreSkipped() {
        assertEquals("60 62", numbers("C", "% a comment\nN:A note for people\nC2 D2 | % and one more\n"));
    }

    /** Whatever the reader can't do gives an error, with the line. The notes are in line 11. On the right: what it says. */
    @Test
    public void testUnknownThingsGiveAnError() {
        String table = """
                CDE | FGAB |            ~ bar 1 of voice 1 has 3 beats
                CDEF | GAB | cdef |     ~ bar 2 of voice 1 has 3 beats, and 4/4 needs 4
                C | FGAB | CD |         ~ the last bar and the upbeat are together 3 beats
                CDEFG |                 ~ bar 1 of voice 1 has 5 beats
                |: CDEF :|              ~ doesn't know repeats
                CDEF |1 GABc |          ~ doesn't know repeats
                C>D E2 |                ~ doesn't know >D
                {d}CDEF |               ~ doesn't know {d}CDEF
                (CD) E2 |               ~ doesn't know (CD)
                "Am"CDEF |              ~ doesn't know "Am"CDEF
                !trill!C4 |             ~ doesn't know !trill!
                !pppp!C4 |              ~ doesn't know !pppp!
                !p!!f!C4 |              ~ a note can't be p and f
                !<(!C2 !<)!D2 |         ~ how loud is it after !<)!?
                !<(!C2 !f!D2 |          ~ the music gets louder here. If that is over, write !<)!!f!
                !<(!C2 !>(!D2 |         ~ the music gets louder or softer already
                !<(!C2 !>)!!p!D2 |      ~ there is no !>(! before this !>)!
                !f!C2 !<)!!ff!D2 |      ~ there is no !<(! before this !<)!
                !f!!<(!C2 !<)!!p!D2 |   ~ the music can't get louder from f to p
                C4 !p! |                ~ there is no note behind the last sign for loud or soft
                .C4 |                   ~ doesn't know .C4
                C | FGAB | CD |         ~ the last bar and the upbeat are together 3 beats
                (5CDEFG |               ~ doesn't know (5C
                (3CDE F G H |           ~ doesn't know H
                (3CD | E4 |             ~ a triplet has three notes
                C4- |                   ~ nothing comes after it
                C3 z- | C4 |            ~ a rest can't have a tie
                C4/3 E2 |               ~ bar 1 of voice 1
                C//2 E2 |               ~ doesn't know C//2
                K:G                     ~ K: can't come after K:
                P:A                     ~ doesn't know P:
                %%MIDI program 1        ~ doesn't know %%MIDI
                [V:2 octave=1] C4 |     ~ this reader knows voices such as
                C,,,,,,,4 |             ~ too low or too high
                """;
        for (String row : table.lines().toList()) {
            String[] parts = row.split("~");
            String message = mistake(START + "K:C\n" + parts[0]);
            assertTrue(message.startsWith("Line 11: "), message);
            assertTrue(message.contains(parts[1].strip()), message);
        }
    }

    @Test
    public void testMistakesInTheHeader() {
        assertTrue(mistake("T:A\nK:C\nC4|").contains("this is missing: C: S: M: L: Q:"));
        assertTrue(mistake(START.replace("%%year 1800\n", "") + "K:C\nC4|").contains("%%year"));
        assertTrue(mistake(START + "K:Ddor\nC4|").contains("Line 10: this reader knows the major and minor keys"));
        assertTrue(mistake(START + "T:Again\nK:C\nC4|").contains("T: is there twice"));
        assertTrue(mistake(START).contains("K: is missing"));
        assertTrue(mistake(START + "C4|\nK:C").contains("the notes start after the line K:"));
        assertTrue(mistake(START.replace("L:1/4", "L:1/0") + "K:C\nC4|").contains("write a length as 1/8"));
        assertTrue(mistake(START.replace("L:1/4", "L:1/99") + "K:C\nC4|").contains("Line 8"));
        assertTrue(mistake(START.replace("M:4/4", "M:4/5") + "K:C\nC4|").contains("Line 7: A meter is two numbers"));
        assertTrue(mistake(START.replace("1/4=100", "fast") + "K:C\nC4|").contains("write the tempo as"));
        assertTrue(mistake(START + "K:C\n").contains("there are no notes"));
    }

    @Test
    public void testVoicesOfDifferentLengths() {
        assertTrue(mistake(START + "K:C\n[V:1] C4 | C4 |\n[V:2] C4 |").contains("voice 2 has 1 bars"));
    }

    @Test
    public void testAChangeWithoutAnEnd() {
        assertTrue(mistake(START + "K:C\n!>(!C4 |").contains("in voice 1, there is no !>)! after the last !>(!"));
    }

    @Test
    public void testNotesAfterAnEmptyLine() {
        assertTrue(mistake(START + "K:C\nC4 |\n\nC4 |").startsWith("Line 13: in abc, a piece ends at an empty line"));
    }
}
