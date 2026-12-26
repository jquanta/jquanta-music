package jquanta.music.pieces;

import org.junit.jupiter.api.Test;

import java.util.List;

import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LayersTest {

    private static Layers storm() {
        Layers storm = new Layers("My storm", 100);
        storm.setChords("Am", "F", "C", "G");
        storm.setRhythm(1, 0.5, 0.5, 1, 1);
        storm.setLoudness("pp", "ff");
        storm.addVoice("Cello", "xx-");
        storm.addVoice("Viola", ".x*");
        return storm;
    }

    @Test
    public void testEverySignIsOneRound() {
        Piece piece = storm().piece();
        assertEquals(48, piece.beats());
        assertEquals(12, piece.bars());
        assertEquals(Scale.minor(PitchClass.A), piece.key());
        assertEquals(List.of("Viola", "Cello"), piece.voices().stream().map(Voice::name).toList());

        Voice cello = piece.voice("Cello");
        assertEquals(List.of(1.0, 0.5, 0.5, 1.0, 1.0), piece.bar(cello, 1).stream().map(TimedNotes::beats).toList());
        assertEquals(List.of(4.0), piece.bar(cello, 9).stream().map(TimedNotes::beats).toList());
        Voice viola = piece.voice("Viola");
        assertTrue(piece.bar(viola, 4).getFirst().isRest());
        assertEquals(5, piece.bar(viola, 5).size());
        assertEquals(8, piece.bar(viola, 9).size());
        assertEquals(List.of(new LoudnessChange(0, 0, "pp"), new LoudnessChange(16, 0, "ff")), cello.loudness());
    }

    @Test
    public void testTheLowestVoiceHasTheRootAndTheOthersAreHigher() {
        Layers layers = new Layers("High", 100);
        String[] names = {"C", "D♭", "D", "E♭", "E", "F", "F#m", "G7", "A♭maj7", "A5", "B♭", "Bm7♭5"};
        layers.setChords(names);
        for (int voice = 0; voice < 8; voice++) {
            layers.addVoice("Voice " + voice, "-");
        }
        List<Voice> voices = layers.piece().voices().reversed();
        for (int chord = 0; chord < names.length; chord++) {
            int before = 0;
            for (Voice voice : voices) {
                Note note = voice.notes().get(chord).notes().getFirst();
                assertTrue(note.midi() > before, voice.name() + " in " + names[chord]);
                before = note.midi();
            }
            assertTrue(before <= 96, "Not too high in " + names[chord] + ": " + before);
        }
        assertEquals(List.of("C3", "D♭3", "D3", "E♭3", "E3", "F2", "F♯2", "G2", "A♭2", "A2", "B♭2", "B2"),
                voices.getFirst().notes().stream().map(moment -> moment.notes().getFirst().toString()).toList());
    }

    @Test
    public void testAWaltz() {
        Layers waltz = new Layers("My waltz", 150);
        waltz.setRhythm(1, 1, 1);
        waltz.addVoice("Left hand", "xx");
        assertEquals(new Meter(3, 4), waltz.piece().meter());
        assertEquals(2, waltz.piece().bars());
    }

    @Test
    public void testMistakes() {
        Layers storm = storm();
        assertEquals("Every voice needs as many signs as the others. Flute has 2, and Cello has 3.",
                assertThrows(IllegalArgumentException.class, () -> storm.addVoice("Flute", "xx")).getMessage());
        assertEquals("The plan of Flute has the sign o. Use only . x - and *",
                assertThrows(IllegalArgumentException.class, () -> storm.addVoice("Flute", "xox")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> storm.setRhythm(1, 0.3));
        assertThrows(IllegalArgumentException.class, () -> storm.setRhythm());
        assertThrows(IllegalArgumentException.class, () -> storm.setRhythm(1, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> storm.setLoudness("fff"));
        assertThrows(IllegalArgumentException.class, () -> storm.setChords());
        assertThrows(IllegalArgumentException.class, () -> storm.setChords("H"));
        assertThrows(IllegalArgumentException.class, () -> new Layers("Empty", 100).piece());
    }
}
