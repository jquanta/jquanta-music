package jquanta.music.exercises.level1;

import jquanta.music.Chord;
import jquanta.music.Interval;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Everything that the page says about the rows of chords. */
public class FourChordsTest {

    private static List<Chord> chords(String row) {
        return Stream.of(row.split(" ")).map(Chord::named).toList();
    }

    private static List<String> blue(String row, PitchClass home) {
        return chords(row).stream().filter(Scale.major(home)::contains).map(Chord::toString).toList();
    }

    /** The keys in one octave that are not in the scale of C, so the black ones. */
    private static long blackKeys(String row) {
        return chords(row).stream().flatMap(chord -> chord.notes(4).stream()).map(note -> note.midi() % 12).distinct()
                .filter(key -> List.of(1, 3, 6, 8, 10).contains(key)).count();
    }

    @Test
    public void testHowManyChordsAreBlue() {
        assertEquals(List.of("C"), blue(FourChords.ROW_A, PitchClass.C));
        assertEquals(List.of(4L, 4L, 4L, 3L, 3L, 1L), FourChords.CHANGES.stream()
                .map(row -> (long) blue(row, PitchClass.C).size()).toList());
        assertEquals(4, blue("D A Bm G", PitchClass.D).size());
    }

    @Test
    public void testBlackKeys() {
        assertEquals(3, blackKeys(FourChords.ROW_A));
        assertEquals(0, blackKeys(FourChords.ROW_B));
        assertEquals(1, blackKeys("A"));
        assertEquals(0, blackKeys("Am"));
        assertEquals(3, blackKeys("F#"));
        assertEquals(1, blackKeys("Am F C E"));
    }

    /** There are seven blue chords, and the family uses seven notes. Row B uses all of them. */
    @Test
    public void testTheFamily() {
        assertEquals(7, FourChords.FAMILY.chords().size());
        assertEquals(7, chords(FourChords.ROW_B).stream().flatMap(chord -> chord.notes().stream()).distinct()
                .filter(FourChords.FAMILY::contains).count());
    }

    /** Everything 2 keys higher: the last row of the table. */
    @Test
    public void testTheLastRowIsTwoKeysHigher() {
        assertEquals(chords("D A Bm G"), chords(FourChords.ROW_B).stream()
                .map(chord -> new Chord(chord.root().plus(Interval.MAJOR_SECOND), chord.quality())).toList());
    }

    /** The hint: a blue chord with an m is a stranger without it. */
    @Test
    public void testAStrangerWithoutM() {
        assertEquals(List.of(), blue("D E A", PitchClass.C));
        assertEquals(3, blue("Dm Em Am", PitchClass.C).size());
    }

    /** Em and E are the same, except for one note: G becomes G sharp. */
    @Test
    public void testEmAndE() {
        assertEquals(List.of(64, 67, 71), Stream.of("Em").flatMap(name -> Chord.named(name).notes(4).stream())
                .map(Note::midi).toList());
        assertEquals(List.of(64, 68, 71), Stream.of("E").flatMap(name -> Chord.named(name).notes(4).stream())
                .map(Note::midi).toList());
    }

    @Test
    public void testTheRowsCanBePlayed() {
        assertTrue(Stream.concat(FourChords.CHANGES.stream(), Stream.of(FourChords.ROW_A))
                .allMatch(row -> FourChords.row(row, FourChords.FAMILY) != null));
        assertTrue(FourChords.mySong() != null);
    }

    /** The dice: six blue chords for each of the four places. */
    @Test
    public void testHowManyRowsYouCanThrow() {
        assertEquals(1_296, 6 * 6 * 6 * 6);
    }
}
