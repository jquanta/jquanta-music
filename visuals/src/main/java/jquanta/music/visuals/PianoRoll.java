package jquanta.music.visuals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Set;
import jquanta.music.Note;

/// Draws the notes on a piano that stands on its side: high notes are at the top, and time goes to the right. Each voice has
/// its own color, and a line shows how it goes to its next note.
final class PianoRoll {

    /// This many beats fit in the picture. Longer music comes in parts.
    static final double MOST_BEATS = 32;
    static final double PIANO_WIDTH = 58;
    /// A note fills this part of its time. The rest is for the line to the next note.
    private static final double BAR = 0.72;
    private static final Set<Integer> BLACK_KEYS = Set.of(1, 3, 6, 8, 10);

    private PianoRoll() {
    }

    /// Where every beat is, from left to right.
    ///
    /// @param left      where the first beat is
    /// @param part      the first beat in the picture. It is more than 0 if the music is too long for one picture
    /// @param beatWidth how wide a beat is
    record Time(double left, double part, double beatWidth) {

        static Time of(Rectangle2D area, Moment moment) {
            double left = area.getX() + PIANO_WIDTH;
            double end = moment.steps().isEmpty() ? 4 : moment.steps().getLast().end();
            double part = Math.floor(Math.clamp(moment.beat(), 0, end - 1e-6) / MOST_BEATS) * MOST_BEATS;
            return new Time(left, part, (area.getMaxX() - left) / Math.min(end - part, MOST_BEATS));
        }

        double x(double beat) {
            return left + (beat - part) * beatWidth;
        }
    }

    /// Draws the piano and the notes.
    static void draw(Graphics2D g, Rectangle2D area, Moment moment) {
        List<Step> steps = moment.steps();
        double beat = moment.beat();
        List<Integer> down = moment.down();
        int lowest = steps.stream().flatMap(step -> step.notes().stream()).mapToInt(Note::midi).min().orElse(60) - 2;
        int highest = steps.stream().flatMap(step -> step.notes().stream()).mapToInt(Note::midi).max().orElse(72) + 2;
        lowest = Math.min(lowest, down.stream().min(Integer::compare).orElse(lowest));
        highest = Math.max(highest, down.stream().max(Integer::compare).orElse(highest));
        double row = area.getHeight() / (highest - lowest + 1);
        Time time = Time.of(area, moment);
        double left = time.left();

        for (int key = lowest; key <= highest; key++) {
            drawKey(g, area, key, area.getMaxY() - (key - lowest + 1) * row, row, down.contains(key));
        }
        Shape everything = g.getClip();
        g.clip(new Rectangle2D.Double(left, area.getY(), area.getMaxX() - left, area.getHeight()));
        g.setStroke(Colors.line(1));
        g.setColor(Colors.LINE);
        for (Step step : steps) {
            double x = time.x(step.start());
            g.draw(new Line2D.Double(x, area.getY(), x, area.getMaxY()));
        }
        for (int i = 0; i < steps.size(); i++) {
            Step next = i + 1 < steps.size() ? steps.get(i + 1) : null;
            drawStep(g, steps.get(i), next, beat, time, area.getMaxY() + lowest * row, row);
        }
        double now = time.x(beat);
        g.setColor(Colors.PATH);
        g.setStroke(Colors.line(2.5));
        g.draw(new Line2D.Double(now, area.getY(), now, area.getMaxY()));
        g.setClip(everything);
    }

    private static void drawKey(Graphics2D g, Rectangle2D area, int key, double y, double row, boolean down) {
        boolean black = BLACK_KEYS.contains(Math.floorMod(key, 12));
        g.setColor(black ? new Color(0xe9eef4) : Color.WHITE);
        g.fill(new Rectangle2D.Double(area.getX(), y, area.getWidth(), row + 0.5));
        double width = black ? PIANO_WIDTH * 0.62 : PIANO_WIDTH - 4;
        g.setColor(down ? Colors.NOW : black ? Colors.TEXT : Color.WHITE);
        g.fill(new Rectangle2D.Double(area.getX(), y, width, row));
        g.setColor(Colors.LINE);
        g.setStroke(Colors.line(1));
        g.draw(new Rectangle2D.Double(area.getX(), y, width, row));
        if (Math.floorMod(key, 12) == 0) {
            g.setColor(Colors.SOFT_TEXT);
            g.setFont(Colors.font(Math.min(row * 0.8, 13), false));
            Colors.center(g, "C" + (key / 12 - 1), area.getX() + PIANO_WIDTH - 20, y + row / 2);
        }
    }

    private static void drawStep(Graphics2D g, Step step, Step next, double beat, Time time, double yOfZero, double row) {
        double x = time.x(step.start());
        double width = step.beats() * time.beatWidth() * BAR;
        boolean sounds = step.soundsAt(beat);
        for (int voice = 0; voice < step.notes().size(); voice++) {
            Note note = step.notes().get(voice);
            Color color = Colors.voice(voice);
            double y = yOfZero - (note.midi() + 1) * row;
            if (next != null && voice < next.notes().size()) {
                double nextY = yOfZero - (next.notes().get(voice).midi() + 1) * row;
                g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 120));
                g.setStroke(Colors.line(Math.min(row * 0.22, 4)));
                g.draw(new Line2D.Double(x + width, y + row / 2, time.x(step.end()), nextY + row / 2));
            }
            Shape bar = new RoundRectangle2D.Double(x, y + row * 0.06, width, row * 0.88, row * 0.5, row * 0.5);
            g.setColor(sounds || beat < step.start() ? color : new Color(color.getRed(), color.getGreen(), color.getBlue(), 150));
            g.fill(bar);
            if (sounds) {
                g.setColor(Colors.NOW);
                g.setStroke(Colors.line(2.5));
                g.draw(bar);
            }
            g.setColor(Color.WHITE);
            g.setFont(Colors.font(Math.clamp(row * 0.72, 6, 15), true));
            if (g.getFontMetrics().stringWidth(note.toString()) < width - 4) {
                Colors.center(g, note.toString(), x + width / 2, y + row / 2);
            }
        }
    }
}
