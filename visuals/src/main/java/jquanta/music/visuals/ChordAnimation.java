package jquanta.music.visuals;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import javax.swing.JPanel;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Arpeggio;
import jquanta.music.Chord;
import jquanta.music.Direction;
import jquanta.music.Note;
import jquanta.music.Progression;
import jquanta.music.Scale;

/// Plays chords, and shows two pictures that move with them, in three steps: create it, add chords, show it.
///
/// ```
/// ChordAnimation music = new ChordAnimation("Four chords", Scale.major(PitchClass.C), 100);
/// music.add(4, Progression.of(Scale.major(PitchClass.C), "I V vi IV"));
/// music.show();
/// ```
///
/// On the left is the circle of fifths. The chords of your key are blue, and always next to each other. Click a chord to hear
/// it. On the right are the notes, with one color for every voice, so you see how each voice moves to the next chord.
///
/// If you add only a chord, the lowest voice plays its root, and the other three move as little as possible. Do you want to
/// choose the notes yourself? Then add them too.
public final class ChordAnimation {

    private static final double MARGIN = 24;
    /// The curve of the tension gets this part of the height.
    private static final double CURVE_PART = 0.26;

    private final Scale key;
    private final ChordWheel wheel;
    private final Player player;
    private ToDoubleFunction<Chord> tension;

    /// Makes an animation without chords.
    ///
    /// @param title          the text above the window
    /// @param key            the scale whose chords get a color
    /// @param beatsPerMinute how fast it goes. Most pop songs have between 90 and 130 beats per minute
    /// @throws IllegalArgumentException if the number of beats is not between 10 and 500
    public ChordAnimation(String title, Scale key, double beatsPerMinute) {
        this.key = key;
        this.wheel = new ChordWheel(key);
        this.player = new Player(title, beatsPerMinute, new WheelAndNotes());
    }

    /// Adds a chord after everything that is there already.
    ///
    /// @param beats how long it sounds
    /// @param chord the chord. It may come from another key
    /// @throws IllegalArgumentException if the number of beats is not more than 0
    public void add(double beats, Chord chord) {
        player.add(beats, chord);
    }

    /// Adds a chord with the notes that you choose, one for each voice.
    ///
    /// @param beats how long it sounds
    /// @param chord the chord
    /// @param notes the notes that play it, from low to high
    /// @throws IllegalArgumentException if a note is not in the chord, or the number of beats is not more than 0
    public void add(double beats, Chord chord, List<Note> notes) {
        player.add(beats, chord, notes);
    }

    /// Adds all chords of a progression.
    ///
    /// @param beats       how long every chord sounds
    /// @param progression the chords
    public void add(double beats, Progression progression) {
        progression.chords().forEach(chord -> add(beats, chord));
    }

    /// Adds a chord as an arpeggio, which is also called a broken chord: its notes sound one after another, and the lowest one
    /// sounds all the time. Java chooses the notes. The last one is the first one again, an octave higher. Of a chord with many
    /// notes, Java leaves out some.
    ///
    /// ```
    /// music.addArpeggio(4, Chord.minor(PitchClass.A), Arpeggio.UP_AND_DOWN);
    /// ```
    ///
    /// @param beats    how long the whole arpeggio lasts
    /// @param chord    the chord
    /// @param arpeggio which way the notes go
    /// @throws IllegalArgumentException if the number of beats is not more than 0
    public void addArpeggio(double beats, Chord chord, Arpeggio arpeggio) {
        player.addArpeggio(beats, chord, arpeggio);
    }

    /// Adds an arpeggio with the notes that you choose, as a piano player with two hands does.
    ///
    /// All short notes have the same length. If the arpeggio comes back, the left hand starts, and the right hand follows one
    /// short note later. So four notes up and back fill a bar of 4 beats: the left hand, and then seven notes. If it only goes
    /// up or down, both hands start together.
    ///
    /// @param beats     how long the whole arpeggio lasts
    /// @param chord     the chord
    /// @param leftHand  the notes that sound all the time
    /// @param rightHand the notes that sound one after another, from low to high. [Chord#notesFrom] helps you to find them
    /// @param arpeggio  which way the notes go
    /// @throws IllegalArgumentException if a hand has no notes, a note is not in the chord, or the number of beats is not more
    ///                                  than 0
    public void addArpeggio(double beats, Chord chord, List<Note> leftHand, List<Note> rightHand, Arpeggio arpeggio) {
        player.addArpeggio(beats, chord, leftHand, rightHand, arpeggio);
    }

    /// Adds notes at a beat that you choose, so a melody can sound at the same time as the chords.
    ///
    /// @param start the beat at which they start. The music starts at beat 0
    /// @param beats how long they sound
    /// @param notes one note or more. They don't have to be in the chord
    /// @throws IllegalArgumentException if there are no notes, the start is less than 0, or the number of beats is not more
    ///                                  than 0
    public void addAt(double start, double beats, Note... notes) {
        player.addAt(start, beats, List.of(notes));
    }

    /// Chooses which way the voices go, for the chords that you add after this. With [Direction#DOWN], no voice above the lowest
    /// one goes up. If there is no room anymore, they start again at the other side. Without this, every voice takes the
    /// closest note, up or down.
    public void setDirection(Direction direction) {
        player.setDirection(direction);
    }

    /// Chooses the instrument. Without this, it is a piano. In the window, you can still choose another one.
    public void setInstrument(Instrument instrument) {
        player.setInstrument(instrument);
    }

    /// Draws a curve below the notes, that shows how tense the music is. You decide what tension means: give a method that
    /// has a number for every chord.
    ///
    /// ```
    /// music.setTension(chord -> chord.notes().size());
    /// ```
    ///
    /// @param tension 0 for a chord at rest, and more for a chord that wants to go on
    public void setTension(ToDoubleFunction<Chord> tension) {
        this.tension = tension;
    }

    /// Adds a ring around the circle of fifths, with the sharps or flats that every key has on paper. Musicians call them the key
    /// signature. The one of your key is blue.
    ///
    /// Every step clockwise from C is one sharp more, and every step the other way is one flat more. A major key and the minor key
    /// next to it have the same ones: C and Am have none.
    ///
    /// ```
    /// music.addKeySignatures();
    /// ```
    public void addKeySignatures() {
        wheel.addSignatures();
    }

    /// Shows the music as sheet music too, in a window of its own below this one. The notes that sound are red. It opens with
    /// [#show()], and has the names of the chords above it. An arpeggio has the left hand on the lower staff, and the right hand on
    /// the upper one. It is always in 4/4: four beats in a bar.
    ///
    /// ```
    /// music.addScore();
    /// ```
    ///
    /// Not every length fits on paper: 0.3 beats doesn't, for example. Then [#show()] gives an [IllegalArgumentException] that
    /// tells you why.
    public void addScore() {
        player.addScore(key);
    }

    /// Plays the music without a picture, and waits until it is over. So you can listen first, and look later with [#show()].
    public void play() {
        player.play();
    }

    /// Opens the window and plays the music. If another window plays, it waits until that music is over.
    public void show() {
        player.show();
    }

    /// The numbers of the notes that sound at this beat.
    List<Integer> notesAt(double beat) {
        return player.notesAt(beat);
    }

    List<Step> steps() {
        return player.steps();
    }

    SheetMusic sheet() {
        return player.sheet(key);
    }

    JPanel panel() {
        return player.panel();
    }

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        player.draw(g, width, height, beat);
    }

    /// The wheel on the left, and the notes on the right.
    private final class WheelAndNotes implements Picture {

        @Override
        public void draw(Graphics2D g, int width, int height, Moment moment) {
            wheel.draw(g, x(width), y(height), radius(width, height), moment);
            double left = width * 0.5;
            double high = height - 2 * MARGIN;
            double curve = tension == null ? 0 : high * CURVE_PART;
            double gap = tension == null ? 0 : MARGIN / 2;
            Rectangle2D notes = new Rectangle2D.Double(left, MARGIN, width - left - 20, high - curve - gap);
            PianoRoll.draw(g, notes, moment);
            if (tension != null) {
                TensionCurve.draw(g, new Rectangle2D.Double(left, notes.getMaxY() + gap, notes.getWidth(), curve), moment, tension);
            }
        }

        @Override
        public Optional<Chord> chordAt(int x, int y, int width, int height, List<Step> steps) {
            return wheel.chordAt(x, y, x(width), y(height), radius(width, height));
        }

        private static double x(int width) {
            return width * 0.245;
        }

        private static double y(int height) {
            return height / 2.0;
        }

        private static double radius(int width, int height) {
            return Math.min(width * 0.23, height * 0.47);
        }
    }
}
