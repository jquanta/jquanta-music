package jquanta.music.visuals;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.List;

/// The colors, fonts and small drawing methods that all pictures share.
final class Colors {

    static final Color BACKGROUND = new Color(0xf4f7fb);
    static final Color TEXT = new Color(0x222222);
    static final Color SOFT_TEXT = new Color(0x5b6572);
    static final Color LINE = new Color(0xc9d3df);
    /// The chords of the key.
    static final Color IN_KEY = new Color(0xcfe0f3);
    /// The chord that is home.
    static final Color HOME = new Color(0x9cc1e8);
    /// The chords of other keys.
    static final Color OTHER = new Color(0xe9edf2);
    /// What sounds now.
    static final Color NOW = new Color(0xf2b632);
    static final Color PATH = new Color(0xb8431f);
    /// The voices from low to high. If there are more voices, the colors start again.
    static final List<Color> VOICES = List.of(new Color(0x5b4a8a), new Color(0x2f8f4e), new Color(0xd9731a), new Color(0x1f5fa8));

    /// How wide a ♯ or a ♭ is, with the space around it, for letters of size 1.
    private static final double SIGN_WIDTH = 0.54;

    private Colors() {
    }

    static Color voice(int number) {
        return VOICES.get(number % VOICES.size());
    }

    static Font font(double size, boolean bold) {
        return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, 1).deriveFont((float) size);
    }

    static BasicStroke line(double width) {
        return new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /// Writes text with its middle at this point.
    ///
    /// Many fonts have no ♯ and ♭, and then these signs come from another font that doesn't fit. So this draws them itself.
    static void center(Graphics2D g, String text, double x, double y) {
        double left = x - write(g, text, 0, 0, false) / 2;
        var metrics = g.getFontMetrics();
        write(g, text, left, y + (metrics.getAscent() - metrics.getDescent()) / 2.0, true);
    }

    /// Writes the text from left to right, or only measures it.
    ///
    /// @param y the line on which the letters stand
    /// @return how wide it is
    private static double write(Graphics2D g, String text, double x, double y, boolean draw) {
        double size = g.getFont().getSize2D();
        double width = 0;
        for (String part : text.splitWithDelimiters("[♯♭]", 0)) {
            boolean sign = part.equals("♯") || part.equals("♭");
            if (draw && sign) {
                drawSign(g, part.equals("♯"), x + width + size * 0.07, y, size);
            } else if (draw) {
                g.drawString(part, (float) (x + width), (float) y);
            }
            width += sign ? size * SIGN_WIDTH : g.getFontMetrics().stringWidth(part);
        }
        return width;
    }

    /// Draws a ♯ or a ♭ that is as high as a capital.
    private static void drawSign(Graphics2D g, boolean sharp, double x, double y, double size) {
        double thin = size * (g.getFont().isBold() ? 0.085 : 0.06);
        Stroke before = g.getStroke();
        g.setStroke(new BasicStroke((float) thin, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        Path2D lines = new Path2D.Double();
        if (sharp) {
            for (double part : new double[] {0.13, 0.31}) {
                lines.moveTo(x + part * size, y + (part < 0.2 ? 0.06 : 0.02) * size);
                lines.lineTo(x + part * size, y - (part < 0.2 ? 0.76 : 0.80) * size);
            }
            g.draw(lines);
            g.setStroke(new BasicStroke((float) (thin * 1.5), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            for (double height : new double[] {0.21, 0.48}) {
                g.draw(new Line2D.Double(x, y - height * size, x + 0.44 * size, y - (height + 0.09) * size));
            }
        } else {
            lines.moveTo(x + 0.06 * size, y - 0.84 * size);
            lines.lineTo(x + 0.06 * size, y - 0.01 * size);
            lines.curveTo(x + 0.22 * size, y - 0.10 * size, x + 0.38 * size, y - 0.24 * size, x + 0.34 * size, y - 0.38 * size);
            lines.curveTo(x + 0.30 * size, y - 0.50 * size, x + 0.14 * size, y - 0.44 * size, x + 0.06 * size, y - 0.32 * size);
            g.draw(lines);
        }
        g.setStroke(before);
    }
}
