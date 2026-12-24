package jquanta.music.visuals;

import java.awt.Graphics2D;
import java.util.List;
import java.util.Optional;
import jquanta.music.Chord;

/// What a window shows while the music plays.
interface Picture {

    /// Draws everything as it is at this moment.
    void draw(Graphics2D g, int width, int height, Moment moment);

    /// The chord at this point of a picture of this size, or nothing.
    ///
    /// @param steps the music, because a picture can choose its place by it
    Optional<Chord> chordAt(int x, int y, int width, int height, List<Step> steps);
}
