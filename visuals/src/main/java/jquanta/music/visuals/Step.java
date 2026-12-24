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

    /// How far the music is on its way to the next step, from 0 to 1. It leaves just before the next step starts.
    double partOfTheWay(double beat) {
        double leaving = Math.min(1, beats / 2);
        double part = Math.clamp((beat - (end() - leaving)) / leaving, 0, 1);
        return part * part * (3 - 2 * part);
    }
}
