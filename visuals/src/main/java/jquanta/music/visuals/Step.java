package jquanta.music.visuals;

import java.util.List;
import jquanta.music.Chord;
import jquanta.music.Note;

/// One chord of the music: when it starts, how long it sounds, and which notes play it. The notes are from low to high, one
/// for each voice.
record Step(Chord chord, double start, double beats, List<Note> notes) {

    double end() {
        return start + beats;
    }

    boolean soundsAt(double beat) {
        return beat >= start && beat < end();
    }
}
