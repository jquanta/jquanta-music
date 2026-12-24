package jquanta.music.visuals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.function.ToDoubleFunction;
import jquanta.music.Chord;

/// Draws how tense the music is, as a line that goes up and down below the notes. It uses the same time as [PianoRoll].
final class TensionCurve {

    private static final double POINTS_PER_BEAT = 12;

    private TensionCurve() {
    }

    static void draw(Graphics2D g, Rectangle2D area, Moment moment, ToDoubleFunction<Chord> tension) {
        List<Step> steps = moment.steps();
        g.setColor(Color.WHITE);
        g.fill(area);
        PianoRoll.Time time = PianoRoll.Time.of(area, moment);
        g.setColor(Colors.SOFT_TEXT);
        g.setFont(Colors.font(12, false));
        Colors.center(g, "tension", area.getX() + PianoRoll.PIANO_WIDTH / 2, area.getCenterY());
        if (steps.isEmpty()) {
            return;
        }
        double[] values = steps.stream().mapToDouble(step -> tension.applyAsDouble(step.chord())).toArray();
        double most = 0;
        for (double value : values) {
            most = Math.max(most, value);
        }
        double names = 22;
        double bottom = area.getMaxY() - names;
        double height = bottom - area.getY() - 12;
        Shape everything = g.getClip();
        g.clip(new Rectangle2D.Double(time.left(), area.getY(), area.getMaxX() - time.left(), area.getHeight()));

        double end = Math.min(steps.getLast().end(), time.part() + PianoRoll.MOST_BEATS);
        Path2D line = new Path2D.Double();
        line.moveTo(time.x(time.part()), y(valueAt(steps, values, time.part()), most, bottom, height));
        for (double beat = time.part(); beat <= end + 1e-9; beat += 1 / POINTS_PER_BEAT) {
            line.lineTo(time.x(beat), y(valueAt(steps, values, beat), most, bottom, height));
        }
        Path2D below = new Path2D.Double(line);
        below.lineTo(time.x(end), bottom);
        below.lineTo(time.x(time.part()), bottom);
        below.closePath();
        g.setColor(new Color(0xf6d9cd));
        g.fill(below);
        g.setColor(Colors.PATH);
        g.setStroke(Colors.line(3));
        g.draw(line);

        g.setFont(Colors.font(13, true));
        for (Step step : steps) {
            boolean now = step.soundsAt(moment.beat());
            double x = time.x(step.start() + step.beats() / 2);
            g.setColor(now ? Colors.PATH : Colors.SOFT_TEXT);
            Colors.center(g, step.chord().toString(), x, area.getMaxY() - names / 2);
        }
        double beat = moment.beat();
        g.setColor(Colors.PATH);
        g.setStroke(Colors.line(2.5));
        g.draw(new Line2D.Double(time.x(beat), area.getY(), time.x(beat), area.getMaxY()));
        if (beat >= 0 && beat < end) {
            double y = y(valueAt(steps, values, beat), most, bottom, height);
            Ellipse2D ball = new Ellipse2D.Double(time.x(beat) - 7, y - 7, 14, 14);
            g.fill(ball);
            g.setColor(Color.WHITE);
            g.setStroke(Colors.line(2));
            g.draw(ball);
        }
        g.setClip(everything);
    }

    private static double y(double value, double most, double bottom, double height) {
        return most <= 0 ? bottom : bottom - Math.max(0, value) / most * height;
    }

    /// The tension at this beat. It keeps the number of the chord, and slides to the next one just before that starts.
    static double valueAt(List<Step> steps, double[] values, double beat) {
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            if (beat >= step.end()) {
                continue;
            }
            if (i + 1 == steps.size()) {
                return values[i];
            }
            double part = step.partOfTheWay(beat);
            return values[i] + (values[i + 1] - values[i]) * part;
        }
        return values[values.length - 1];
    }
}
