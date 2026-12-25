package jquanta.music.visuals;

import static jquanta.music.PitchClass.*;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.PitchClass;

/// Draws Euler's map of notes, and the walk of the music over it.
final class Tonnetz implements Picture {

    private static final List<PitchClass> NAMES = List.of(C, C_SHARP, D, E_FLAT, E, F, F_SHARP, G, A_FLAT, A, B_FLAT, B);
    private static final int FIFTH = 7;
    private static final int THIRD = 4;
    /// How high a triangle is, if its sides are 1.
    private static final double HIGH = Math.sqrt(3) / 2;
    /// At least so many triangles are in the picture, however short the walk is.
    private static final double LEAST_WIDE = 7;
    private static final double LEAST_HIGH = 3.4;
    private static final Color MAJOR = new Color(0xe1ecf8);
    private static final Color MINOR = new Color(0xf0f3f7);

    /// A triangle on the map. A major chord has its root and its fifth below, and its third above them. A minor chord has its
    /// third below them.
    ///
    /// @param right how many fifths its root is to the right
    /// @param up    how many major thirds its root is up
    /// @param major does it point up?
    record Triangle(int right, int up, boolean major) {

        Chord chord() {
            return new Chord(name(right, up), major ? ChordQuality.MAJOR : ChordQuality.MINOR);
        }

        /// The three notes, as steps to the right and up.
        List<int[]> corners() {
            return List.of(new int[] {right, up}, new int[] {right + 1, up},
                    major ? new int[] {right, up + 1} : new int[] {right + 1, up - 1});
        }

        double middleX() {
            return corners().stream().mapToDouble(corner -> x(corner[0], corner[1])).sum() / 3;
        }

        double middleY() {
            return corners().stream().mapToDouble(corner -> y(corner[1])).sum() / 3;
        }

        double distanceTo(Triangle other) {
            return Math.hypot(middleX() - other.middleX(), middleY() - other.middleY());
        }
    }

    /// Which part of the map is in the picture.
    ///
    /// @param x    the place on the map in the middle of the picture
    /// @param y    the same, from high to low
    /// @param side how many points one side of a triangle is
    private record View(double x, double y, double side, int width, int height) {

        static View of(List<Triangle> walk, int width, int height) {
            double left = walk.stream().mapToDouble(Triangle::middleX).min().orElse(0);
            double right = walk.stream().mapToDouble(Triangle::middleX).max().orElse(0);
            double top = walk.stream().mapToDouble(Triangle::middleY).min().orElse(0);
            double bottom = walk.stream().mapToDouble(Triangle::middleY).max().orElse(0);
            double side = Math.min(width / Math.max(LEAST_WIDE, right - left + 2.2),
                    height / Math.max(LEAST_HIGH, bottom - top + 2.2));
            return new View((left + right) / 2, (top + bottom) / 2, side, width, height);
        }

        Point2D point(double mapX, double mapY) {
            return new Point2D.Double(width / 2.0 + (mapX - x) * side, height / 2.0 + (mapY - y) * side);
        }

        Point2D middle(Triangle triangle) {
            return point(triangle.middleX(), triangle.middleY());
        }

        /// All triangles that are in the picture, also those with only a corner in it.
        List<Triangle> triangles() {
            List<Triangle> all = new ArrayList<>();
            int rows = (int) Math.ceil(height / side / 2 / HIGH) + 2;
            int columns = (int) Math.ceil(width / side / 2) + 2;
            int middleRow = (int) Math.round(-y / HIGH);
            for (int up = middleRow - rows; up <= middleRow + rows; up++) {
                int middle = (int) Math.round(x - up / 2.0);
                for (int right = middle - columns; right <= middle + columns; right++) {
                    all.add(new Triangle(right, up, true));
                    all.add(new Triangle(right, up, false));
                }
            }
            return all;
        }
    }

    private static double x(int right, int up) {
        return right + up / 2.0;
    }

    private static double y(int up) {
        return -up * HIGH;
    }

    private static PitchClass name(int right, int up) {
        return NAMES.get(Math.floorMod(FIFTH * right + THIRD * up, NAMES.size()));
    }

    /// The triangle of this chord that is closest to another one. It is empty if the chord is not major or minor.
    static Optional<Triangle> closest(Chord chord, Triangle from) {
        ChordQuality quality = Picture.firstThree(chord).map(Chord::quality).orElse(null);
        if (quality != ChordQuality.MAJOR && quality != ChordQuality.MINOR) {
            return Optional.empty();
        }
        Triangle best = null;
        for (int up = from.up - 3; up <= from.up + 3; up++) {
            for (int right = from.right - 6; right <= from.right + 6; right++) {
                Triangle here = new Triangle(right, up, quality == ChordQuality.MAJOR);
                if (name(right, up).soundsLike(chord.root())
                        && (best == null || here.distanceTo(from) < best.distanceTo(from) - 1e-9)) {
                    best = here;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /// The places of the music, one for every step. A chord without a place stays where the music was.
    static List<Triangle> walk(List<Step> steps) {
        List<Triangle> walk = new ArrayList<>();
        Triangle now = new Triangle(0, 0, true);
        for (Step step : steps) {
            now = closest(step.chord(), now).orElse(now);
            walk.add(now);
        }
        return walk;
    }

    @Override
    public void draw(Graphics2D g, int width, int height, Moment moment) {
        List<Triangle> walk = walk(moment.steps());
        View view = View.of(walk, width, height);
        Triangle now = null;
        for (int i = 0; i < walk.size() && moment.clicked() == null; i++) {
            now = moment.steps().get(i).soundsAt(moment.beat()) ? walk.get(i) : now;
        }
        List<Triangle> all = view.triangles();
        for (Triangle triangle : all) {
            boolean sounds = triangle.equals(now) || triangle.chord().equals(moment.clicked());
            Path2D shape = new Path2D.Double();
            for (int[] corner : triangle.corners()) {
                Point2D point = view.point(x(corner[0], corner[1]), y(corner[1]));
                if (shape.getCurrentPoint() == null) {
                    shape.moveTo(point.getX(), point.getY());
                } else {
                    shape.lineTo(point.getX(), point.getY());
                }
            }
            shape.closePath();
            g.setColor(sounds ? Colors.NOW : walk.contains(triangle) ? Colors.HOME : triangle.major ? MAJOR : MINOR);
            g.fill(shape);
            g.setColor(Color.WHITE);
            g.setStroke(Colors.line(view.side * 0.02));
            g.draw(shape);
        }
        if (moment.clicked() == null) {
            drawWalk(g, view, walk, moment);
        }
        for (Triangle triangle : all) {
            Point2D middle = view.middle(triangle);
            boolean strong = walk.contains(triangle) || triangle.chord().equals(moment.clicked());
            g.setColor(strong ? Colors.TEXT : Colors.SOFT_TEXT);
            g.setFont(Colors.font(view.side * 0.125, strong));
            Colors.center(g, triangle.chord().toString(), middle.getX(), middle.getY() + view.side * (triangle.major ? 0.13 : -0.13));
        }
        drawNotes(g, view, all, moment);
    }

    private static void drawWalk(Graphics2D g, View view, List<Triangle> walk, Moment moment) {
        Point2D ball = null;
        for (int i = 0; i < walk.size(); i++) {
            Step step = moment.steps().get(i);
            Point2D from = view.middle(walk.get(i));
            Point2D to = i + 1 < walk.size() ? view.middle(walk.get(i + 1)) : from;
            boolean isNow = step.soundsAt(moment.beat());
            if (!from.equals(to)) {
                g.setColor(new Color(Colors.PATH.getRed(), Colors.PATH.getGreen(), Colors.PATH.getBlue(),
                        isNow ? 230 : moment.beat() >= step.end() ? 130 : 60));
                g.setStroke(Colors.line(view.side * (isNow ? 0.035 : 0.022)));
                g.draw(new Line2D.Double(from, to));
            }
            if (isNow) {
                double part = step.partOfTheWay(moment.beat());
                ball = new Point2D.Double(from.getX() + (to.getX() - from.getX()) * part,
                        from.getY() + (to.getY() - from.getY()) * part);
            }
        }
        if (ball != null) {
            double size = view.side * 0.055;
            Ellipse2D circle = new Ellipse2D.Double(ball.getX() - size, ball.getY() - size, 2 * size, 2 * size);
            g.setColor(Colors.PATH);
            g.fill(circle);
            g.setColor(Color.WHITE);
            g.setStroke(Colors.line(view.side * 0.015));
            g.draw(circle);
        }
    }

    private static void drawNotes(Graphics2D g, View view, List<Triangle> all, Moment moment) {
        Chord chord = moment.chord().orElse(null);
        for (Triangle triangle : all) {
            // Every note is the root of exactly one major triangle
            if (triangle.major) {
                PitchClass name = name(triangle.right, triangle.up);
                Point2D point = view.point(x(triangle.right, triangle.up), y(triangle.up));
                boolean melody = moment.melody().stream().anyMatch(note -> note.pitchClass().soundsLike(name));
                boolean sounds = melody || chord != null && chord.hasSoundOf(name);
                // A note of the melody is bigger, so you can follow it
                double size = view.side * (melody ? 0.21 : 0.15);
                Ellipse2D circle = new Ellipse2D.Double(point.getX() - size, point.getY() - size, 2 * size, 2 * size);
                g.setColor(sounds ? Colors.PATH : Color.WHITE);
                g.fill(circle);
                g.setColor(melody ? Color.WHITE : sounds ? Colors.PATH : Colors.LINE);
                g.setStroke(Colors.line(view.side * (melody ? 0.03 : 0.012)));
                g.draw(circle);
                g.setColor(sounds ? Color.WHITE : Colors.TEXT);
                g.setFont(Colors.font(view.side * (melody ? 0.19 : 0.14), true));
                Colors.center(g, name.toString(), point.getX(), point.getY());
            }
        }
    }

    @Override
    public Optional<Chord> chordAt(int x, int y, int width, int height, List<Step> steps) {
        View view = View.of(walk(steps), width, height);
        Point2D point = new Point2D.Double(x, y);
        return view.triangles().stream()
                .min((one, two) -> Double.compare(view.middle(one).distance(point), view.middle(two).distance(point)))
                .map(Triangle::chord);
    }
}
