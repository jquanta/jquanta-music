package jquanta.music.visuals;

import java.util.List;
import jquanta.music.Note;

/// Notes that sound together with the chords, such as a part of a melody or of an arpeggio. They are not a [Step] of the music.
record Extra(double start, double beats, List<Note> notes) {

    double end() {
        return start + beats;
    }

    boolean soundsAt(double beat) {
        return beat >= start && beat < end();
    }
}
