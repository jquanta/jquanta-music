package jquanta.common.sound;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/// Looks at sheet music without a window. It is in the package of JQuanta Common, because the rest of a program can't do that.
public final class OnPaper {

    /// The pixels between two lines of a staff.
    private static final double SIZE = 16;

    private OnPaper() {
    }

    /// The page, just as the window shows it, but twice as large.
    public static BufferedImage picture(SheetMusic music, int width) {
        Engraver.Page page = music.page(width / SIZE);
        BufferedImage image = new BufferedImage(width, (int) Math.ceil(page.height() * SIZE), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        SheetMusic.draw(g, page, SIZE, -1);
        g.dispose();
        return image;
    }

    /// What you hear when the window plays it.
    public static SimpleSound sound(SheetMusic music) {
        return music.sound(Instrument.PIANO);
    }
}
