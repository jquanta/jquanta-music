package jquanta.music.exercises.level1;

import jquanta.music.pieces.Motif;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Remix;
import jquanta.music.pieces.TimedNotes;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks what the page says about Sakura, and about every version of it. */
public class CherryBlossomsTest {

    private static final Piece SAKURA = CherryBlossoms.SAKURA;
    private static final Piece TUNE = CherryBlossoms.TUNE;

    /** Step 1: 18 bars in almost a minute, and the singer stops after about 40 seconds. */
    @Test
    public void testHowLong() {
        assertEquals(18, SAKURA.bars());
        assertEquals(14, TUNE.bars());
        assertEquals(54, SAKURA.beats() * 60 / SAKURA.beatsPerMinute(), 0.01);
        assertEquals(42, notes(TUNE).getLast().end() * 60 / SAKURA.beatsPerMinute(), 0.01);
    }

    /** Step 1: the first six notes are two times the same three. The koto plays the second round one octave higher. */
    @Test
    public void testTheBeginning() {
        assertEquals(keys(TUNE).subList(0, 3), keys(TUNE).subList(3, 6));
        List<TimedNotes> sung = between(notes(TUNE), 24, 40);
        List<TimedNotes> koto = between(SAKURA.voice("Koto").notes().stream().filter(n -> !n.isRest()).toList(), 24, 40);
        assertEquals(sung.stream().map(n -> top(n) + 12).toList(), koto.stream().map(CherryBlossomsTest::top).toList());
    }

    /** Step 2: seven heights, five names, 12 keys from the lowest C to the highest one. */
    @Test
    public void testFiveNotes() {
        assertEquals(List.of(59, 60, 64, 65, 69, 71, 72), new ArrayList<>(new TreeSet<>(keys(TUNE))));
        assertEquals(Set.of(4, 5, 9, 11, 0), names(TUNE));
    }

    /** Step 2: ten long notes. Six are a B, three are an F, and the only E is the last note. */
    @Test
    public void testLongNotes() {
        List<Integer> longNotes = notes(TUNE).stream().filter(n -> n.beats() == 2).map(n -> top(n) % 12).toList();
        assertEquals(10, longNotes.size());
        assertEquals(6, longNotes.stream().filter(name -> name == 11).count());
        assertEquals(3, longNotes.stream().filter(name -> name == 5).count());
        assertEquals(List.of(9), IntStream.range(0, 10).filter(i -> longNotes.get(i) == 4).boxed().toList());
        assertTrue(notes(TUNE).stream().allMatch(n -> n.beats() <= 2));
        assertEquals(2, notes(TUNE).getLast().beats());
    }

    /** Step 2: bars 3 to 6 come back in bars 7 to 10, and the plan is ABBAC. */
    @Test
    public void testThePlan() {
        assertEquals(List.of(8.0, 24.0), Motif.tune(SAKURA, "Voice", 3, 6).placesIn(TUNE).stream()
                .map(Motif.Place::start).toList());
        assertEquals(sound(TUNE), sound(CherryBlossoms.sakura("E2")));
    }

    /** Step 3: 49 moves, and only 4 of them skip a height. In another order, there are about 24 jumps. */
    @Test
    public void testSmallSteps() {
        assertEquals(50, notes(TUNE).size());
        assertEquals(4, jumps(TUNE));
        assertEquals(4, jumps(Remix.backwards(TUNE)));
        double average = IntStream.range(0, 2000).map(i -> jumps(Remix.mixedUp(TUNE))).average().orElseThrow();
        assertEquals(24.5, average, 1);
    }

    /** Step 3: what stays the same, and what doesn't. */
    @Test
    public void testTheVersions() {
        Piece other = CherryBlossoms.otherMood();
        assertEquals(rhythm(TUNE), rhythm(other));
        assertEquals(Set.of(4, 7, 9, 11, 2), names(other));
        assertEquals(directions(keys(TUNE)), directions(keys(other)));
        // No neighbors anymore: the smallest step is 2 keys
        assertEquals(1, smallestStep(TUNE));
        assertEquals(2, smallestStep(other));

        Piece even = Remix.sameLengths(TUNE);
        assertEquals(keys(TUNE), keys(even));
        assertTrue(notes(even).stream().allMatch(n -> n.beats() == 1));

        Piece mixed = Remix.mixedUp(TUNE);
        assertEquals(rhythm(TUNE), rhythm(mixed));
        assertEquals(keys(TUNE).stream().sorted().toList(), keys(mixed).stream().sorted().toList());

        assertEquals(keys(TUNE).reversed(), keys(Remix.backwards(TUNE)));
    }

    /** Step 4: part A comes three times, part B starts higher than A ever gets, and the longest note is the last one. */
    @Test
    public void testMyTune() {
        Piece mine = CherryBlossoms.myTune();
        assertEquals(10, mine.bars());
        assertEquals(List.of(0.0, 8.0, 24.0), Motif.tune(mine, "Tune", 1, 2).placesIn(mine).stream()
                .map(Motif.Place::start).toList());
        int highestInA = between(notes(mine), 0, 8).stream().mapToInt(CherryBlossomsTest::top).max().orElseThrow();
        assertTrue(top(between(notes(mine), 16, 24).getFirst()) > highestInA);
        assertEquals(4, notes(mine).getLast().beats());
        assertEquals(1, notes(mine).stream().filter(n -> n.beats() == 4).count());
        assertEquals(10, CherryBlossoms.myBrightTune().bars());
    }

    /** Extra challenge: only one note isn't one of the five. It's a D of the koto, in bar 13, where the singer is silent. */
    @Test
    public void testTheVisitor() {
        List<TimedNotes> visitors = SAKURA.voices().stream().flatMap(voice -> voice.notes().stream())
                .filter(n -> n.notes().stream().anyMatch(note -> !names(TUNE).contains(note.midi() % 12))).toList();
        assertEquals(1, visitors.size());
        assertEquals(48, visitors.getFirst().start());
        assertEquals(74, top(visitors.getFirst()));
        assertTrue(notes(TUNE).stream().noneMatch(n -> n.start() < 49 && n.end() > 48));
    }

    /** Extra challenge: only black keys, and it's the version with two other notes, one key lower. */
    @Test
    public void testOnlyBlackKeys() {
        Piece black = CherryBlossoms.onlyBlackKeys();
        assertEquals(Set.of(1, 3, 6, 8, 10), names(black));
        assertEquals(keys(CherryBlossoms.otherMood()).stream().map(key -> key - 1).toList(), keys(black));
    }

    /** Extra challenge: another end changes one note only. */
    @Test
    public void testAnotherEnd() {
        List<Integer> other = keys(CherryBlossoms.sakura("F2"));
        assertEquals(keys(TUNE).subList(0, 49), other.subList(0, 49));
        assertNotEquals(keys(TUNE).getLast(), other.getLast());
    }

    /** Extra challenge: E G A B D has the same steps as the solo of Twelve bars, C Eb F G Bb. */
    @Test
    public void testTheSameKindAsTheBlues() {
        Set<Integer> blues = Set.of(0, 3, 5, 7, 10);
        assertEquals(Set.of(4, 7, 9, 11, 2), names(CherryBlossoms.myBrightTune()));
        // From E to C is 8 keys up
        assertEquals(blues, names(CherryBlossoms.myBrightTune()).stream().map(key -> (key + 8) % 12).collect(Collectors.toSet()));
    }

    private static List<TimedNotes> notes(Piece piece) {
        return piece.voices().getFirst().notes().stream().filter(n -> !n.isRest()).toList();
    }

    private static List<TimedNotes> between(List<TimedNotes> notes, double from, double to) {
        return notes.stream().filter(n -> n.start() >= from && n.start() < to).toList();
    }

    private static int top(TimedNotes moment) {
        return moment.notes().getLast().midi();
    }

    private static List<Integer> keys(Piece piece) {
        return notes(piece).stream().map(CherryBlossomsTest::top).toList();
    }

    private static Set<Integer> names(Piece piece) {
        return keys(piece).stream().map(key -> key % 12).collect(Collectors.toSet());
    }

    private static List<String> rhythm(Piece piece) {
        return notes(piece).stream().map(n -> n.start() + " " + n.beats()).toList();
    }

    private static List<String> sound(Piece piece) {
        return notes(piece).stream().map(n -> n.start() + " " + n.beats() + " " + top(n)).toList();
    }

    private static List<Integer> directions(List<Integer> keys) {
        return IntStream.range(1, keys.size()).mapToObj(i -> Integer.signum(keys.get(i) - keys.get(i - 1))).toList();
    }

    /** How many moves skip one height or more, of the heights in the piece. */
    private static int jumps(Piece piece) {
        List<Integer> heights = new ArrayList<>(new TreeSet<>(keys(piece)));
        List<Integer> places = keys(piece).stream().map(heights::indexOf).toList();
        return (int) IntStream.range(1, places.size()).filter(i -> Math.abs(places.get(i) - places.get(i - 1)) > 1).count();
    }

    private static int smallestStep(Piece piece) {
        List<Integer> heights = new ArrayList<>(new TreeSet<>(keys(piece)));
        return IntStream.range(1, heights.size()).map(i -> heights.get(i) - heights.get(i - 1)).min().orElseThrow();
    }
}
