package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jquanta.music.PitchClass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    /**
     * One voice, from a low A up to a high D. The homepage tells when it is at its highest and at its lowest for the first time: at "de imis",
     * from the depths, and at "super sidera", above the stars.
     */
    @Test
    public void testHildegard() {
        Piece piece = Pieces.get("chant/hildegard/karitas_habundat");
        assertEquals(1, piece.voices().size());
        List<TimedNotes> notes = piece.voices().getFirst().notes().stream().filter(moment -> !moment.isRest()).toList();
        assertEquals(184, notes.size());
        assertEquals("[D5]", firstWith(notes, notes.stream().mapToInt(PiecesTest::key).max().orElseThrow()).notes().toString());
        assertEquals("[A3]", firstWith(notes, notes.stream().mapToInt(PiecesTest::key).min().orElseThrow()).notes().toString());
        assertEquals(28, firstWith(notes, 74).start() * 60 / piece.beatsPerMinute(), 0.5);
        assertEquals(40, firstWith(notes, 57).start() * 60 / piece.beatsPerMinute(), 0.5);
        assertEquals("[D4]", notes.getLast().notes().toString());
    }

    private static int key(TimedNotes moment) {
        return moment.notes().getFirst().midi();
    }

    private static TimedNotes firstWith(List<TimedNotes> notes, int key) {
        return notes.stream().filter(moment -> key(moment) == key).findFirst().orElseThrow();
    }

    /** Three times, the voices begin from high to low. The fourth time, the alto is first. And only near the end, all four sing at once. */
    @Test
    public void testJosquin() {
        Piece piece = Pieces.get("classical/josquin/ave_maria_virgo_serena");
        assertEquals(List.of("Soprano", "Alto", "Tenor", "Bass"), piece.voices().stream().map(Voice::name).toList());
        assertEquals(31, piece.bars());
        assertEquals(List.of(1, 8, 16, 25), phrases(piece, "Soprano"));
        assertEquals(List.of(3, 10, 18, 23), phrases(piece, "Alto"));
        assertEquals(List.of(5, 12, 20, 26), phrases(piece, "Tenor"));
        assertEquals(List.of(7, 14, 22, 28), phrases(piece, "Bass"));
        double together = piece.voices().stream().flatMap(voice -> voice.notes().stream()).map(TimedNotes::start).sorted()
                .filter(beat -> piece.voices().stream().allMatch(voice -> sings(voice, beat))).findFirst().orElseThrow();
        assertEquals(45, together * 60 / piece.beatsPerMinute(), 0.5);
    }

    /** In which bar a voice begins to sing after at least a whole bar of rest, or at the start. */
    private static List<Integer> phrases(Piece piece, String name) {
        List<Integer> bars = new ArrayList<>();
        double end = -piece.beats();
        for (TimedNotes moment : piece.voice(name).notes()) {
            if (!moment.isRest()) {
                if (moment.start() - end >= piece.beats() / piece.bars()) {
                    bars.add((int) (moment.start() * piece.bars() / piece.beats()) + 1);
                }
                end = moment.start() + moment.beats();
            }
        }
        return bars;
    }

    private static boolean sings(Voice voice, double beat) {
        return voice.notes().stream().anyMatch(moment -> !moment.isRest() && moment.start() <= beat && beat < moment.start() + moment.beats());
    }

    /** Two sentences of nine notes with the same rhythm: the first one goes up, the second one comes down. Everybody plays them together. */
    @Test
    public void testMozart() {
        Piece piece = Pieces.get("classical/mozart/eine_kleine_nachtmusik");
        assertEquals(27, piece.bars());
        assertEquals(49, piece.beats() * 60 / piece.beatsPerMinute(), 0.5);
        for (Voice voice : piece.voices()) {
            List<TimedNotes> question = voice.notes().stream().filter(moment -> !moment.isRest() && moment.start() < 8).toList();
            List<TimedNotes> answer = voice.notes().stream().filter(moment -> !moment.isRest() && moment.start() >= 8 && moment.start() < 16).toList();
            assertEquals(9, question.size(), voice.name());
            assertEquals(question.stream().map(moment -> moment.start() + 8).toList(), answer.stream().map(TimedNotes::start).toList(), voice.name());
            assertEquals(question.stream().map(TimedNotes::beats).toList(), answer.stream().map(TimedNotes::beats).toList(), voice.name());
            assertEquals(7, top(question.getLast()) - top(question.getFirst()), voice.name() + " climbs");
            assertEquals(-10, top(answer.getLast()) - top(answer.getFirst()), voice.name() + " comes down");
            assertFalse(sings(voice, 7.5), "It is silent after the question");
            assertFalse(sings(voice, 15.5), "It is silent after the answer");
        }
    }

    private static int top(TimedNotes moment) {
        return moment.notes().getLast().midi();
    }

    /** The flute plays the same tune two times: first alone, and then above a chord that isn't home, which would be E major. */
    @Test
    public void testDebussy() {
        Piece piece = Pieces.get("classical/debussy/apres_midi_d_un_faune");
        assertEquals(12, piece.bars());
        assertEquals(49, piece.beats() * 60 / piece.beatsPerMinute(), 0.5);
        double bar = piece.beats() / piece.bars();
        List<TimedNotes> flute = piece.voice("Flute").notes().stream().filter(moment -> !moment.isRest()).toList();
        List<TimedNotes> first = flute.stream().filter(moment -> moment.start() < 4 * bar).toList();
        List<TimedNotes> second = flute.stream().filter(moment -> moment.start() >= 4 * bar).toList();
        assertEquals(first.stream().map(TimedNotes::notes).toList(), second.stream().map(TimedNotes::notes).toList());
        assertEquals(first.stream().map(moment -> moment.start() + 8 * bar).toList(), second.stream().map(TimedNotes::start).toList());
        List<Voice> others = piece.voices().stream().filter(voice -> !voice.name().equals("Flute")).toList();
        assertTrue(others.stream().flatMap(voice -> voice.notes().stream()).allMatch(moment -> moment.isRest() || moment.start() >= 3 * bar));
        assertEquals(Set.of(2, 6, 9), others.stream().filter(voice -> !voice.name().startsWith("Horn"))
                .flatMap(voice -> voice.notes().stream()).filter(moment -> moment.start() == 8 * bar)
                .flatMap(moment -> moment.notes().stream()).map(note -> note.midi() % 12).collect(Collectors.toSet()), "D, F sharp and A");
    }

    /** The bass has the same four notes 14 times. The first time, the singer waits, and later many sentences start in the middle of them. */
    @Test
    public void testStrozzi() {
        Piece piece = Pieces.get("classical/strozzi/che_si_puo_fare");
        assertEquals(56, piece.bars());
        assertEquals(1664, piece.year());
        assertEquals("[E3, D3, C3, B2]", piece.voice("Bass").notes().stream().limit(4).map(moment -> moment.notes().getFirst()).toList()
                .toString());
        assertEquals(14, Motif.tune(piece, "Bass", 1, 4).placesIn(piece).size());
        List<Integer> starts = new ArrayList<>();
        boolean silent = true;
        for (TimedNotes moment : piece.voice("Voice").notes()) {
            if (silent && !moment.isRest()) {
                starts.add((int) (moment.start() / 3) % 4 + 1);
            }
            silent = moment.isRest();
        }
        assertEquals(List.of(1, 3, 3, 1, 1, 3, 2, 3, 3, 1), starts, "On which note of the bass the singer starts again after a rest");
    }

    /** From bar 5 on, the left hand is steady: it only plays on the beat or halfway. The right hand often plays just in between. */
    @Test
    public void testJoplin() {
        Piece piece = Pieces.get("ragtime/joplin/the_entertainer");
        assertEquals(20, piece.bars());
        assertEquals(40, piece.beats());
        assertEquals(0, between(piece, "Left hand"));
        assertEquals(38, between(piece, "Right hand"));
        assertEquals(List.of(8.0, 24.0), Motif.tune(piece, "Right hand", 5, 6).placesIn(piece).stream().map(Motif.Place::start).toList());
    }

    /** How many times a hand starts a note that is not on a beat, and not halfway, from bar 5 on. */
    private static long between(Piece piece, String hand) {
        return piece.voice(hand).notes().stream().filter(moment -> !moment.isRest() && moment.start() >= 8 && moment.start() % 0.5 != 0)
                .count();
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
