package jquanta.music.visuals;

import static jquanta.music.PitchClass.*;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import jquanta.common.sound.Clef;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Chord;
import jquanta.music.ChordQuality;
import jquanta.music.Interval;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.ScaleKind;

/// Draws the circle of fifths. Each step clockwise is a perfect fifth up. Outside are the major chords, then the minor chords
/// that share the most notes with them, and inside the diminished ones. The chords of one key are always next to each other.
///
/// Around the chords, there can be one more ring, with the sharps or flats of every key.
final class ChordWheel {

    private static final List<PitchClass> CIRCLE = List.of(C, G, D, A, E, B, F_SHARP, D_FLAT, A_FLAT, E_FLAT, B_FLAT, F);
    private static final double SECTOR = 360.0 / CIRCLE.size();

    /// With the ring of sharps and flats, the chords get this part of the radius.
    private static final double CHORDS = 0.76;
    /// The middle of the ring of sharps and flats, and how high a staff is, as parts of the radius.
    private static final double SIGNATURE = 0.885;
    private static final double STAFF = 0.085;

    /// The rings from the outside to the inside. The radius is a part of the radius of all chords together.
    enum Ring {
        MAJOR(ChordQuality.MAJOR, 1.00, 0.74, 0.115),
        MINOR(ChordQuality.MINOR, 0.74, 0.50, 0.085),
        DIMINISHED(ChordQuality.DIMINISHED, 0.50, 0.32, 0.055);

        private final ChordQuality quality;
        private final double outside;
        private final double inside;
        private final double letters;

        Ring(ChordQuality quality, double outside, double inside, double letters) {
            this.quality = quality;
            this.outside = outside;
            this.inside = inside;
            this.letters = letters;
        }

        /// The chord of this ring in one sector: C, then Am, then Bdim.
        Chord chord(int sector) {
            PitchClass major = CIRCLE.get(sector);
            return new Chord(switch (this) {
                case MAJOR -> major;
                case MINOR -> major.minus(Interval.MINOR_THIRD);
                case DIMINISHED -> major.minus(Interval.MINOR_SECOND);
            }, quality);
        }
    }

    /// One place on the wheel.
    record Place(Ring ring, int sector) {
    }

    private final Scale key;
    private boolean signatures;

    ChordWheel(Scale key) {
        this.key = key;
    }

    void addSignatures() {
        signatures = true;
    }

    /// Draws the wheel, the way through the chords, and the chord of this moment.
    void draw(Graphics2D g, double centerX, double centerY, double wholeRadius, Moment moment) {
        double radius = chordRadius(wholeRadius);
        if (signatures) {
            for (int sector = 0; sector < CIRCLE.size(); sector++) {
                drawSignature(g, sector, centerX, centerY, wholeRadius);
            }
        }
        Chord now = moment.chord().orElse(null);
        for (Ring ring : Ring.values()) {
            for (int sector = 0; sector < CIRCLE.size(); sector++) {
                drawPlace(g, new Place(ring, sector), centerX, centerY, radius, now);
            }
        }
        if (moment.clicked() == null) {
            drawWay(g, centerX, centerY, radius, moment.steps(), moment.beat());
        }
        // The names come on top of the way, so that you can always read them
        for (Ring ring : Ring.values()) {
            for (int sector = 0; sector < CIRCLE.size(); sector++) {
                drawName(g, new Place(ring, sector), centerX, centerY, radius, now);
            }
        }
        drawCenter(g, centerX, centerY, radius, now);
    }

    private void drawPlace(Graphics2D g, Place place, double x, double y, double radius, Chord now) {
        Chord chord = nameInKey(place.ring.chord(place.sector));
        Optional<Integer> degree = key.degreeOf(chord);
        Color color = isAt(place, now) ? Colors.NOW : degree.isEmpty() ? Colors.OTHER : degree.get() == 1 ? Colors.HOME : Colors.IN_KEY;
        Area area = area(place.sector, x, y, place.ring.inside * radius, place.ring.outside * radius);
        g.setColor(color);
        g.fill(area);
        g.setColor(Color.WHITE);
        g.setStroke(Colors.line(radius * 0.008));
        g.draw(area);
    }

    /// One sector of a ring.
    private static Area area(int sector, double x, double y, double inside, double outside) {
        double start = 90 - sector * SECTOR - SECTOR / 2;
        Area area = new Area(new Arc2D.Double(x - outside, y - outside, 2 * outside, 2 * outside, start, SECTOR, Arc2D.PIE));
        area.subtract(new Area(new Ellipse2D.Double(x - inside, y - inside, 2 * inside, 2 * inside)));
        return area;
    }

    /// The sharps or flats of the major key and the minor key in this sector. Those of the key of the music are on blue.
    private void drawSignature(Graphics2D g, int sector, double x, double y, double radius) {
        Area area = area(sector, x, y, CHORDS * radius, radius);
        g.setColor(sector == home() ? Colors.IN_KEY : Color.WHITE);
        g.fill(area);
        g.setColor(Colors.LINE);
        g.setStroke(Colors.line(radius * 0.004));
        g.draw(area);
        Point2D middle = at(sector, SIGNATURE, x, y, radius);
        SheetMusic.drawKey(g, Clef.TREBLE, signature(sector).toString(), middle.getX(), middle.getY(), STAFF * radius);
    }

    /// The major key whose sharps or flats are in this sector. It has the name of the major chord there. Only if that key would
    /// need more than seven sharps or flats, it is the same key of the piano with the simpler name: A♭, and not G♯.
    PitchClass signature(int sector) {
        PitchClass name = nameInKey(Ring.MAJOR.chord(sector)).root();
        boolean canBeWritten = Scale.major(name).notes().stream().allMatch(note -> Math.abs(note.accidental().semitones()) <= 1);
        return canBeWritten ? name : CIRCLE.get(sector);
    }

    /// The sector of the key of the music. A minor key has the sharps or flats of the major key that is a minor third higher.
    private int home() {
        PitchClass major = key.kind() == ScaleKind.MAJOR ? key.tonic() : key.tonic().plus(Interval.MINOR_THIRD);
        return IntStream.range(0, CIRCLE.size()).filter(sector -> CIRCLE.get(sector).soundsLike(major)).findFirst().orElseThrow();
    }

    private double chordRadius(double wholeRadius) {
        return signatures ? CHORDS * wholeRadius : wholeRadius;
    }

    private void drawName(Graphics2D g, Place place, double x, double y, double radius, Chord now) {
        Chord chord = nameInKey(place.ring.chord(place.sector));
        Optional<Integer> degree = key.degreeOf(chord);
        boolean soundsNow = isAt(place, now);
        Point2D middle = middle(place, x, y, radius);
        g.setColor(degree.isPresent() || soundsNow ? Colors.TEXT : Colors.SOFT_TEXT);
        double size = place.ring.letters * radius;
        g.setFont(Colors.font(size, degree.isPresent() || soundsNow));
        double up = degree.isPresent() ? size * 0.45 : 0;
        Colors.center(g, shortName(chord), middle.getX(), middle.getY() - up);
        if (degree.isPresent()) {
            g.setFont(Colors.font(size * 0.72, false));
            Colors.center(g, numeral(chord), middle.getX(), middle.getY() + size * 0.62);
        }
    }

    private static boolean isAt(Place place, Chord chord) {
        return chord != null && place(chord).filter(place::equals).isPresent();
    }

    /// A line from chord to chord, and a ball that goes along it. The ball leaves just before the next chord starts.
    private void drawWay(Graphics2D g, double x, double y, double radius, List<Step> steps, double beat) {
        Point2D ball = null;
        List<Optional<Place>> way = way(steps);
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            Optional<Place> from = way.get(i);
            if (from.isEmpty()) {
                continue;
            }
            Point2D start = dot(from.get(), x, y, radius);
            if (step.soundsAt(beat)) {
                ball = start;
            }
            Optional<Place> to = i + 1 < steps.size() ? way.get(i + 1) : Optional.empty();
            if (to.isEmpty() || to.equals(from)) {
                continue;
            }
            Point2D end = dot(to.get(), x, y, radius);
            QuadCurve2D curve = curve(start, end, x, y);
            boolean isNow = step.soundsAt(beat);
            boolean isDone = beat >= step.end();
            g.setColor(new Color(Colors.PATH.getRed(), Colors.PATH.getGreen(), Colors.PATH.getBlue(),
                    isNow ? 230 : isDone ? 110 : 40));
            g.setStroke(Colors.line(radius * (isNow ? 0.016 : 0.010)));
            g.draw(curve);
            if (isNow) {
                ball = pointOf(curve, step.partOfTheWay(beat));
            }
        }
        if (ball != null) {
            double size = radius * 0.034;
            Ellipse2D circle = new Ellipse2D.Double(ball.getX() - size, ball.getY() - size, 2 * size, 2 * size);
            g.setColor(Colors.PATH);
            g.fill(circle);
            g.setColor(Color.WHITE);
            g.setStroke(Colors.line(radius * 0.010));
            g.draw(circle);
        }
    }

    private void drawCenter(Graphics2D g, double x, double y, double radius, Chord now) {
        double inside = Ring.DIMINISHED.inside * radius;
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x - inside, y - inside, 2 * inside, 2 * inside));
        g.setColor(now == null ? Colors.LINE : Colors.NOW);
        g.setStroke(Colors.line(radius * 0.015));
        g.draw(new Ellipse2D.Double(x - inside, y - inside, 2 * inside, 2 * inside));
        g.setColor(Colors.TEXT);
        String name = now == null ? key.tonic().toString() : now.toString();
        double size = radius * (name.length() > 5 ? 0.10 : name.length() > 3 ? 0.14 : 0.20);
        g.setFont(Colors.font(size, true));
        Colors.center(g, name, x, y - radius * 0.05);
        g.setFont(Colors.font(radius * 0.075, false));
        g.setColor(Colors.SOFT_TEXT);
        Colors.center(g, now == null ? key.kind().toString() : key.degreeOf(now).isPresent() ? numeral(now) : "another key", x,
                y + radius * 0.14);
    }

    /// The chord at this point of the picture, or nothing.
    Optional<Chord> chordAt(double pointX, double pointY, double centerX, double centerY, double wholeRadius) {
        double distance = Math.hypot(pointX - centerX, pointY - centerY) / chordRadius(wholeRadius);
        double degrees = Math.toDegrees(Math.atan2(pointX - centerX, centerY - pointY));
        int sector = Math.floorMod(Math.round(degrees / SECTOR), CIRCLE.size());
        for (Ring ring : Ring.values()) {
            if (distance <= ring.outside && distance > ring.inside) {
                return Optional.of(nameInKey(ring.chord(sector)));
            }
        }
        return Optional.empty();
    }

    /// In the key of G♭ major, the chord is called G♭, and not F♯. Outside the key, an E♯ is simply an F.
    private Chord nameInKey(Chord chord) {
        Chord simple = chord.root().equals(E.plus(new Interval(0, 1))) ? new Chord(F, chord.quality()) : chord;
        return key.chords().stream()
                .filter(own -> own.quality() == chord.quality() && own.root().soundsLike(chord.root())).findFirst().orElse(simple);
    }

    /// Where this chord is on the wheel. A chord of more notes, such as G7, is at the place of its first three notes. A chord
    /// that is not major, minor or diminished, such as Esus4, has no place.
    private static Optional<Place> place(Chord chord) {
        Chord three = Picture.firstThree(chord).orElse(chord);
        for (Ring ring : Ring.values()) {
            for (int sector = 0; sector < CIRCLE.size(); sector++) {
                Chord here = ring.chord(sector);
                if (here.quality() == three.quality() && here.root().soundsLike(three.root())) {
                    return Optional.of(new Place(ring, sector));
                }
            }
        }
        return Optional.empty();
    }

    /// The places of the music, one for every step. A chord without a place stays where the music was.
    static List<Optional<Place>> way(List<Step> steps) {
        List<Optional<Place>> way = new ArrayList<>();
        Optional<Place> now = Optional.empty();
        for (Step step : steps) {
            Optional<Place> last = now;
            now = place(step.chord()).or(() -> last);
            way.add(now);
        }
        return way;
    }

    private String numeral(Chord chord) {
        return new Progression(key, List.of(chord)).numerals().getFirst();
    }

    private static String shortName(Chord chord) {
        return chord.quality() == ChordQuality.DIMINISHED ? chord.root() + "°" : chord.toString();
    }

    private static Point2D middle(Place place, double x, double y, double radius) {
        return at(place.sector, (place.ring.outside + place.ring.inside) / 2, x, y, radius);
    }

    /// The point where the way goes through: near the inner side, so that you can still read the name.
    private static Point2D dot(Place place, double x, double y, double radius) {
        return at(place.sector, place.ring.inside + 0.035, x, y, radius);
    }

    private static Point2D at(int sector, double part, double x, double y, double radius) {
        double angle = Math.toRadians(sector * SECTOR);
        return new Point2D.Double(x + Math.sin(angle) * part * radius, y - Math.cos(angle) * part * radius);
    }

    /// Bends a little toward the center.
    private static QuadCurve2D curve(Point2D from, Point2D to, double x, double y) {
        double middleX = (from.getX() + to.getX()) / 2;
        double middleY = (from.getY() + to.getY()) / 2;
        return new QuadCurve2D.Double(from.getX(), from.getY(), middleX + (x - middleX) * 0.25, middleY + (y - middleY) * 0.25,
                to.getX(), to.getY());
    }

    private static Point2D pointOf(QuadCurve2D curve, double part) {
        double rest = 1 - part;
        return new Point2D.Double(
                rest * rest * curve.getX1() + 2 * rest * part * curve.getCtrlX() + part * part * curve.getX2(),
                rest * rest * curve.getY1() + 2 * rest * part * curve.getCtrlY() + part * part * curve.getY2());
    }
}
