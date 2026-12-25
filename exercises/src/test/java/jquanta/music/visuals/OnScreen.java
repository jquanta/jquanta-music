package jquanta.music.visuals;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

import jquanta.music.Chord;

/// Looks at an animation without a window. It is in the package of the animations, because the rest of a program can't do that.
public final class OnScreen {

    private OnScreen() {
    }

    /// The chords that it plays, in order.
    public static List<Chord> chords(ChordAnimation music) {
        return music.steps().stream().map(Step::chord).toList();
    }

    /// What the window shows at this beat.
    public static BufferedImage picture(ChordAnimation music, double beat) {
        return picture(g -> music.draw(g, 1120, 560, beat));
    }

    /// What the window shows at this beat.
    public static BufferedImage picture(TonnetzAnimation map, double beat) {
        return picture(g -> map.draw(g, 1120, 560, beat));
    }

    private static BufferedImage picture(Consumer<Graphics2D> drawing) {
        BufferedImage image = new BufferedImage(1120, 560, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        drawing.accept(g);
        g.dispose();
        return image;
    }
}
