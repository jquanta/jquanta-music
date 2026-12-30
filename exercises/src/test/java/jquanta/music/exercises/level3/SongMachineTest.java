package jquanta.music.exercises.level3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jquanta.music.exercises.level3.SongMachine.Sung;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.Pieces;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SongMachineTest {

    private static final List<List<Integer>> SONGS = SongMachine.SONGS.stream().map(SongMachine::keys).toList();

    private static List<Sung> song(String name) {
        return SongMachine.sung(Pieces.get("folk/traditional/" + name));
    }

    /** Step 1: eight songs, 394 notes, and only 12 different keys. */
    @Test
    public void testTheSongs() {
        assertEquals(8, SONGS.size());
        List<Integer> all = SONGS.stream().flatMap(List::stream).toList();
        assertEquals(394, all.size());
        Map<Integer, Integer> counts = SongMachine.counts(all);
        assertEquals(12, counts.size());
        assertEquals(97, counts.get(60));
        assertEquals(65, counts.get(62));
        assertEquals(78, counts.get(64));
        assertEquals(52, all.stream().mapToInt(key -> key).min().orElseThrow());
        assertEquals(72, all.stream().mapToInt(key -> key).max().orElseThrow());
        for (Piece song : SongMachine.SONGS) {
            assertEquals(1, song.voices().size());
            assertEquals(song.beats(), SongMachine.beats(SongMachine.sung(song)));
        }
    }

    /** Step 1: Twinkle, Twinkle, Little Star from C. All songs end on the home note, except Lightly Row. */
    @Test
    public void testTheHomeNote() {
        assertEquals(List.of(60, 60, 67, 67, 69, 69, 67), song("twinkle").stream().limit(7).map(Sung::key).toList());
        for (Piece song : SongMachine.SONGS) {
            int last = song.title().equals("Lightly Row") ? 64 : 60;
            assertEquals(last, SongMachine.keys(song).getLast(), song.title());
        }
    }

    /** Step 2: what comes after the home note. */
    @Test
    public void testAfterTheHomeNote() {
        assertEquals(Map.of(60, 34, 62, 22, 64, 13, 57, 9, SongMachine.END, 7, 59, 4, 67, 4, 55, 3, 69, 1),
                SongMachine.counts(SongMachine.learn(SONGS, 1).get(List.of(60))));
    }

    /** Step 3: every step of an invented melody is a step from one of the songs. */
    @Test
    public void testInvent() {
        for (int back = 1; back <= 8; back++) {
            Map<List<Integer>, List<Integer>> learned = SongMachine.learn(SONGS, back);
            List<Integer> melody = SongMachine.invent(learned, back, new Random(back));
            for (int i = 0; i <= melody.size(); i++) {
                int next = i < melody.size() ? melody.get(i) : SongMachine.END;
                assertTrue(learned.get(SongMachine.last(melody.subList(0, i), back)).contains(next));
            }
        }
    }

    /** Step 4: the more notes it looks back, the less it can choose. */
    @Test
    public void testCanChoose() {
        int[] percent = {100, 91, 71, 40, 25, 16, 11, 9};
        for (int back = 1; back <= 8; back++) {
            assertEquals(percent[back - 1], Math.round(100 * SongMachine.canChoose(SongMachine.learn(SONGS, back))));
        }
    }

    /** Step 4: the chance of an old song. */
    @Test
    public void testOldSong() {
        int[] percent = {0, 0, 0, 0, 1, 10, 31, 39};
        for (int back = 1; back <= 8; back++) {
            assertEquals(percent[back - 1], Math.round(100 * SongMachine.oldSong(SONGS, back)));
        }
        assertTrue(SongMachine.oldSong(SONGS, 4) < 0.0001);
    }

    /** Step 4: the same chance, by really inventing 5000 melodies. */
    @Test
    public void testOldSongByTrying() {
        Random random = new Random(1);
        Map<List<Integer>, List<Integer>> learned = SongMachine.learn(SONGS, 8);
        int old = 0;
        for (int i = 0; i < 5000; i++) {
            old += SONGS.contains(SongMachine.invent(learned, 8, random)) ? 1 : 0;
        }
        assertEquals(SongMachine.oldSong(SONGS, 8), old / 5000.0, 0.03);
    }

    /** The extra challenges: if it knows 8 notes, it can choose at 7 places, and always between places of the same song. */
    @Test
    public void testItOnlyChoosesInsideOneSong() {
        int places = 0;
        for (Map.Entry<List<Integer>, List<Integer>> entry : SongMachine.learn(SONGS, 8).entrySet()) {
            if (entry.getKey().size() == 8 && SongMachine.counts(entry.getValue()).size() > 1) {
                places++;
                assertEquals(1, SONGS.stream().filter(song -> Collections.indexOfSubList(song, entry.getKey()) >= 0).count());
            }
        }
        assertEquals(7, places);
    }

    /** Step 5: a beat before the first bar has a place too. */
    @Test
    public void testPlace() {
        assertEquals(1, SongMachine.place(-1));
        assertEquals(1.5, SongMachine.place(-0.5));
        assertEquals(0.5, SongMachine.place(6.5));
    }

    /** Step 5: a good song has 32 beats, ends on the home note, and is new. About 9 in 1000 are good. */
    @Test
    public void testGoodSong() {
        Random random = new Random(2);
        for (int i = 0; i < 20; i++) {
            List<Sung> song = SongMachine.goodSong(random);
            assertTrue(SongMachine.isGood(song));
            assertFalse(SONGS.contains(song.stream().map(Sung::key).toList()));
            assertEquals(32, SongMachine.sound(song).beats());
        }
        var learned = SongMachine.learnRhythm(2);
        int good = 0;
        for (int i = 0; i < 20000; i++) {
            double upbeat = SongMachine.SONGS.get(random.nextInt(8)).upbeat();
            good += SongMachine.isGood(SongMachine.inventWithRhythm(learned, 2, upbeat, random)) ? 1 : 0;
        }
        assertEquals(0.009, good / 20000.0, 0.003);
    }

    /** The extra challenges: Au clair de la lune has the plan A A B A, and so does ours. */
    @Test
    public void testThePlan() {
        List<Sung> lune = song("au_clair_de_la_lune");
        List<Sung> a = lune.subList(0, 11);
        assertEquals(16, SongMachine.beats(a));
        assertEquals(a, lune.subList(11, 22));
        assertEquals(a, lune.subList(33, 44));
        List<Sung> song = SongMachine.songWithPlan(new Random(3));
        assertEquals(32, SongMachine.beats(song));
        assertEquals(60, song.getLast().key());
    }

    /** The extra challenge: with Sakura, there are nine songs. The machine still sings an old one in 37% of the cases. */
    @Test
    public void testOneMoreSong() {
        List<List<Integer>> nine = new ArrayList<>(SONGS);
        nine.add(SongMachine.keys(Pieces.get("folk/traditional/sakura")));
        assertEquals(444, nine.stream().mapToInt(List::size).sum());
        assertEquals(16, nine.stream().flatMap(List::stream).distinct().count());
        assertEquals(39, Math.round(100 * SongMachine.oldSong(SONGS, 8)));
        assertEquals(37, Math.round(100 * SongMachine.oldSong(nine, 8)));
    }
}
