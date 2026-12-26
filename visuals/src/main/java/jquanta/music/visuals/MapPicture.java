package jquanta.music.visuals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.ToIntBiFunction;
import jquanta.common.sound.Loudness;
import jquanta.music.Note;
import jquanta.music.pieces.Motif;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/// Draws the map of a whole piece: all notes of all voices, and below them how many notes there are, and how loud they are.
///
/// @param piece    the piece
/// @param marked   the places that get another color
/// @param touch    how loud a note is, from 1 to 127, or 0 if you don't hear it
/// @param byHeight are the notes of all voices together, with the high ones at the top? Otherwise, every voice has its own row
/// @param width    how wide the picture is
/// @param height   how high the picture is
record MapPicture(Piece piece, List<Motif.Place> marked, ToIntBiFunction<Voice, TimedNotes> touch, boolean byHeight, int width,
                  int height) {

    static final Color MARKED = new Color(0xd9731a);
    private static final Color MARKED_BACK = new Color(0xfbe3d0);
    private static final Color NOTE = new Color(0x1f5fa8);
    private static final Color SILENT = new Color(0xc3ccd6);
    private static final Color STRIP = new Color(0x7f93a8);

    private static final double LEFT = 132;
    private static final double RIGHT = 22;
    private static final double TOP = 40;
    /// The part below the notes, with the numbers of the bars and the two strips.
    private static final double BELOW = 176;
    private static final double STRIP_HEIGHT = 56;
    private static final double GAP = 6;
    private static final int MOST_NUMBERS = 14;
    private static final double SMALLEST_NOTE = 2.6;
    /// A strip starts a bit below the softest sign, and ends a bit above the loudest one.
    private static final double SOFTEST = 20;
    private static final double LOUDEST = 120;

    private double right() {
        return width - RIGHT;
    }

    private double bottom() {
        return height - BELOW;
    }

    private double x(double beat) {
        return LEFT + beat / piece.beats() * (right() - LEFT);
    }

    private double barStart(int bar) {
        return piece.upbeat() + (bar - 1) * piece.meter().beats();
    }

    /// The bar with this beat. The upbeat is bar 0.
    static int barAt(Piece piece, double beat) {
        int bar = (int) Math.floor((beat - piece.upbeat()) / piece.meter().beats() + 1e-6) + 1;
        return Math.clamp(bar, 0, piece.bars());
    }

    private Rectangle2D row(int number) {
        double rowHeight = (bottom() - TOP) / piece.voices().size();
        return new Rectangle2D.Double(LEFT, TOP + number * rowHeight + GAP / 2, right() - LEFT, rowHeight - GAP);
    }

    /// The number of the voice whose name is at this point, or nothing.
    OptionalInt voiceAt(int px, int py) {
        if (byHeight || px >= LEFT || py < TOP || py >= bottom()) {
            return OptionalInt.empty();
        }
        return OptionalInt.of((int) ((py - TOP) / (bottom() - TOP) * piece.voices().size()));
    }

    /// The start of the bar at this point, or nothing.
    OptionalDouble beatAt(int px, int py) {
        if (px < LEFT || px >= right() || py < TOP) {
            return OptionalDouble.empty();
        }
        double beat = (px - LEFT) / (right() - LEFT) * piece.beats();
        return OptionalDouble.of(Math.max(0, barStart(barAt(piece, beat))));
    }

    /// Draws everything, with a line at the beat of now.
    void draw(Graphics2D g, double beat) {
        Colors.smooth(g);
        g.setColor(Colors.BACKGROUND);
        g.fillRect(0, 0, width, height);
        if (byHeight) {
            drawByHeight(g);
        } else {
            for (int i = 0; i < piece.voices().size(); i++) {
                drawRow(g, piece.voices().get(i), row(i), beat);
            }
        }
        int[] notes = new int[piece.bars() + 1];
        int[] all = new int[piece.bars() + 1];
        int[] loudness = new int[piece.bars() + 1];
        for (Voice voice : piece.voices()) {
            for (TimedNotes moment : voice.notes()) {
                int bar = barAt(piece, moment.start());
                int loud = moment.isRest() ? 0 : touch.applyAsInt(voice, moment);
                all[bar] += moment.notes().size();
                notes[bar] += loud > 0 ? moment.notes().size() : 0;
                loudness[bar] = Math.max(loudness[bar], loud);
            }
        }
        drawNumbers(g);
        drawBusy(g, notes, all, height - 2 * STRIP_HEIGHT - 26);
        drawLoudness(g, loudness, height - STRIP_HEIGHT - 12);
        drawTop(g, beat, notes, loudness);
        g.setColor(Colors.PATH);
        g.setStroke(Colors.line(2));
        g.draw(new Line2D.Double(x(beat), TOP - 2, x(beat), height - 12));
    }

    private void drawTop(Graphics2D g, double beat, int[] notes, int[] loudness) {
        int bar = barAt(piece, Math.min(beat, piece.beats() - 1e-3));
        g.setFont(Colors.font(17, true));
        g.setColor(Colors.TEXT);
        g.drawString(piece.title(), 16, 26);
        String now = (bar == 0 ? "Upbeat" : "Bar " + bar) + ":  " + notes[bar] + (notes[bar] == 1 ? " note" : " notes")
                + (loudness[bar] == 0 ? "" : ",  " + words(loudness[bar]));
        g.setFont(Colors.font(15, true));
        g.setColor(Colors.PATH);
        g.drawString(now, (float) (right() - g.getFontMetrics().stringWidth(now)), 26);
    }

    /// Such as "very soft (pp)", for the sign that is the closest one.
    static String words(int number) {
        Loudness closest = Loudness.VERY_SOFT;
        for (Loudness loudness : Loudness.values()) {
            if (Math.abs(loudness.number() - number) < Math.abs(closest.number() - number)) {
                closest = loudness;
            }
        }
        String words = switch (closest) {
            case VERY_SOFT -> "very soft";
            case SOFT -> "soft";
            case MEDIUM_SOFT -> "a bit soft";
            case MEDIUM_LOUD -> "a bit loud";
            case LOUD -> "loud";
            case VERY_LOUD -> "very loud";
        };
        return words + " (" + closest.sign() + ")";
    }

    private void drawRow(Graphics2D g, Voice voice, Rectangle2D row, double beat) {
        g.setColor(Color.WHITE);
        g.fill(row);
        boolean heard = voice.notes().stream().anyMatch(moment -> hears(voice, moment));
        boolean sounds = voice.notes().stream()
                .anyMatch(moment -> beat >= moment.start() && beat < moment.end() && hears(voice, moment));
        Rectangle2D name = new Rectangle2D.Double(12, row.getY(), LEFT - 20, row.getHeight());
        g.setColor(sounds ? Colors.NOW : heard ? Colors.IN_KEY : Colors.OTHER);
        g.fill(new RoundRectangle2D.Double(name.getX(), name.getY(), name.getWidth(), name.getHeight(), 10, 10));
        g.setFont(fitting(g, voice.name(), name.getWidth() - 10, Math.min(14, row.getHeight() * 0.8)));
        g.setColor(heard ? Colors.TEXT : Colors.SOFT_TEXT);
        Colors.center(g, voice.name(), name.getCenterX(), name.getCenterY());
        if (!heard) {
            double half = g.getFontMetrics().stringWidth(voice.name()) / 2.0;
            g.setStroke(Colors.line(1.2));
            g.draw(new Line2D.Double(name.getCenterX() - half, name.getCenterY(), name.getCenterX() + half, name.getCenterY()));
        }
        IntSummaryStatistics keys = keys(List.of(voice));
        drawPlaces(g, voice, row);
        drawNotes(g, voice, row, keys, false);
        drawNotes(g, voice, row, keys, true);
    }

    private static java.awt.Font fitting(Graphics2D g, String text, double space, double size) {
        g.setFont(Colors.font(size, true));
        double wide = g.getFontMetrics().stringWidth(text);
        return Colors.font(wide > space ? size * space / wide : size, true);
    }

    private void drawByHeight(Graphics2D g) {
        Rectangle2D area = new Rectangle2D.Double(LEFT, TOP + GAP / 2, right() - LEFT, bottom() - TOP - GAP);
        g.setColor(Color.WHITE);
        g.fill(area);
        IntSummaryStatistics keys = keys(piece.voices());
        g.setFont(Colors.font(13, false));
        for (int key = keys.getMin(); key <= keys.getMax(); key++) {
            if (key % 12 == 0) {
                double y = noteY(area, keys, key) + noteHeight(area, keys) / 2;
                g.setColor(Colors.LINE);
                g.setStroke(Colors.line(1));
                g.draw(new Line2D.Double(LEFT, y, right(), y));
                g.setColor(Colors.SOFT_TEXT);
                Colors.center(g, "C" + (key / 12 - 1), LEFT - 20, y);
            }
        }
        g.setFont(Colors.font(14, true));
        g.setColor(Colors.TEXT);
        Colors.center(g, "High", 48, area.getY() + 14);
        Colors.center(g, "Low", 48, area.getMaxY() - 14);
        for (boolean tune : new boolean[] {false, true}) {
            piece.voices().forEach(voice -> drawNotes(g, voice, area, keys, tune));
        }
    }

    private static IntSummaryStatistics keys(List<Voice> voices) {
        IntSummaryStatistics keys = voices.stream().flatMap(voice -> voice.notes().stream())
                .flatMap(moment -> moment.notes().stream()).mapToInt(Note::midi).summaryStatistics();
        if (keys.getCount() == 0) {
            keys.accept(60);
        }
        return keys;
    }

    private static double noteHeight(Rectangle2D area, IntSummaryStatistics keys) {
        return Math.clamp(area.getHeight() / (keys.getMax() - keys.getMin() + 3), SMALLEST_NOTE, 7);
    }

    /// The top of a note with this key.
    private static double noteY(Rectangle2D area, IntSummaryStatistics keys, int key) {
        double high = noteHeight(area, keys);
        double room = area.getHeight() - high - 6;
        int range = keys.getMax() - keys.getMin();
        return area.getY() + 3 + (range == 0 ? room / 2 : room * (keys.getMax() - key) / range);
    }

    /// The marked places have another background too, so that you don't need the colors to see them.
    private void drawPlaces(Graphics2D g, Voice voice, Rectangle2D row) {
        g.setColor(MARKED_BACK);
        marked.stream().filter(place -> place.voice().equals(voice.name())).forEach(place -> {
            double from = x(place.start());
            g.fill(new Rectangle2D.Double(from, row.getY(), x(place.start() + place.beats()) - from, row.getHeight()));
        });
    }

    private void drawNotes(Graphics2D g, Voice voice, Rectangle2D area, IntSummaryStatistics keys, boolean tune) {
        double high = noteHeight(area, keys);
        for (TimedNotes moment : voice.notes()) {
            if (moment.isRest() || isMarked(voice, moment) != tune) {
                continue;
            }
            g.setColor(!hears(voice, moment) ? SILENT : tune ? MARKED : NOTE);
            double from = x(moment.start());
            // A small gap shows where the next note starts
            double wide = Math.max(1, (x(moment.end()) - from) * 0.86);
            for (Note note : moment.notes()) {
                g.fill(new Rectangle2D.Double(from, noteY(area, keys, note.midi()), wide, high));
            }
        }
    }

    private boolean hears(Voice voice, TimedNotes moment) {
        return !moment.isRest() && touch.applyAsInt(voice, moment) > 0;
    }

    private boolean isMarked(Voice voice, TimedNotes moment) {
        return isMarked(marked, voice, moment);
    }

    static boolean isMarked(List<Motif.Place> marked, Voice voice, TimedNotes moment) {
        return marked.stream().anyMatch(place -> place.voice().equals(voice.name()) && place.has(moment.start()));
    }

    private void drawNumbers(Graphics2D g) {
        int step = 1;
        while (piece.bars() > MOST_NUMBERS * step) {
            step *= 2;
        }
        g.setFont(Colors.font(13, false));
        for (int bar = 1; bar <= piece.bars(); bar += step) {
            double at = x(barStart(bar));
            g.setColor(new Color(0x40808fa0, true));
            g.setStroke(Colors.line(1));
            g.draw(new Line2D.Double(at, TOP, at, height - 12));
            g.setColor(Colors.SOFT_TEXT);
            g.drawString(String.valueOf(bar), (float) at + 3, (float) bottom() + 15);
        }
        g.setFont(Colors.font(13, true));
        g.setColor(Colors.TEXT);
        g.drawString("Bar", 16, (float) bottom() + 15);
    }

    private void stripName(Graphics2D g, String name, double top) {
        g.setFont(Colors.font(13, true));
        g.setColor(Colors.TEXT);
        g.drawString(name, 16, (float) (top + STRIP_HEIGHT / 2 + 4));
    }

    /// How many notes start in each bar. The highest one is the busiest bar with all voices, so that you see what is missing.
    private void drawBusy(Graphics2D g, int[] notes, int[] all, double top) {
        stripName(g, "How many notes", top);
        int most = 1;
        for (int count : all) {
            most = Math.max(most, count);
        }
        for (int bar = 0; bar < notes.length; bar++) {
            double from = x(Math.max(0, barStart(bar)));
            double wide = x(Math.min(piece.beats(), barStart(bar + 1))) - from - 1;
            if (wide <= 0) {
                continue;
            }
            g.setColor(Colors.LINE);
            bar(g, from, wide, top, STRIP_HEIGHT * all[bar] / most);
            g.setColor(STRIP);
            bar(g, from, wide, top, STRIP_HEIGHT * notes[bar] / most);
        }
    }

    private static void bar(Graphics2D g, double from, double wide, double top, double high) {
        g.fill(new Rectangle2D.Double(from, top + STRIP_HEIGHT - high, wide, high));
    }

    private void drawLoudness(Graphics2D g, int[] loudness, double top) {
        stripName(g, "How loud", top);
        g.setFont(Colors.font(12, true));
        g.setStroke(Colors.line(1));
        for (Loudness sign : List.of(Loudness.VERY_SOFT, Loudness.VERY_LOUD)) {
            double y = loudY(sign.number(), top);
            g.setColor(Colors.LINE);
            g.draw(new Line2D.Double(LEFT, y, right(), y));
            g.setColor(Colors.SOFT_TEXT);
            Colors.center(g, sign.sign(), LEFT - 14, y);
        }
        Path2D line = new Path2D.Double();
        boolean on = false;
        for (int bar = 0; bar < loudness.length; bar++) {
            double from = x(Math.max(0, barStart(bar)));
            double to = x(Math.min(piece.beats(), barStart(bar + 1)));
            if (loudness[bar] == 0 || to <= from) {
                on = false;
                continue;
            }
            double y = loudY(loudness[bar], top);
            if (on) {
                line.lineTo(from, y);
            } else {
                line.moveTo(from, y);
            }
            line.lineTo(to, y);
            on = true;
        }
        g.setColor(Colors.TEXT);
        g.setStroke(Colors.line(2.4));
        g.draw(line);
    }

    private static double loudY(double number, double top) {
        return top + STRIP_HEIGHT * (LOUDEST - number) / (LOUDEST - SOFTEST);
    }
}
