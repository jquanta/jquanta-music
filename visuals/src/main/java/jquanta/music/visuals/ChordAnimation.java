package jquanta.music.visuals;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Chord;
import jquanta.music.Interval;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.VoiceLeading;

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

    /// How many voices play above the lowest one, if you don't choose the notes yourself.
    private static final int UPPER_VOICES = 3;
    /// The root of the first chord is in this octave.
    private static final int FIRST_OCTAVE = 4;
    /// The lowest voice stays below the others, so it goes no higher than this.
    private static final Note HIGHEST_LOW_VOICE = PitchClass.E_FLAT.inOctave(3);
    /// A chord that you click sounds this many beats.
    private static final double CLICK_BEATS = 2;
    private static final int MILLIS_PER_PICTURE = 16;
    private static final double BEFORE_THE_START = -1;

    private final String title;
    private final Scale key;
    private final double beatsPerMinute;
    private final ChordWheel wheel;
    private final List<Step> steps = new ArrayList<>();

    private Instrument instrument = Instrument.PIANO;
    private SimpleSound sound;
    /// A chord that somebody clicked, and its sound.
    private Chord clicked;
    private SimpleSound clickedSound;

    /// Makes an animation without chords.
    ///
    /// @param title          the text above the window
    /// @param key            the scale whose chords get a color
    /// @param beatsPerMinute how fast it goes. Most pop songs have between 90 and 130 beats per minute
    /// @throws IllegalArgumentException if the number of beats is not between 10 and 500
    public ChordAnimation(String title, Scale key, double beatsPerMinute) {
        this.title = title;
        this.key = key;
        this.beatsPerMinute = beatsPerMinute;
        this.wheel = new ChordWheel(key);
        this.sound = new SimpleSound(instrument, beatsPerMinute);
    }

    /// Adds a chord after everything that is there already.
    ///
    /// @param beats how long it sounds
    /// @param chord the chord. It may come from another key
    /// @throws IllegalArgumentException if the number of beats is not more than 0
    public void add(double beats, Chord chord) {
        add(beats, chord, nextNotes(chord));
    }

    /// Adds a chord with the notes that you choose, one for each voice.
    ///
    /// @param beats how long it sounds
    /// @param chord the chord
    /// @param notes the notes that play it, from low to high
    /// @throws IllegalArgumentException if a note is not in the chord, or the number of beats is not more than 0
    public void add(double beats, Chord chord, List<Note> notes) {
        for (Note note : notes) {
            if (!chord.hasSoundOf(note.pitchClass())) {
                throw new IllegalArgumentException("The note " + note + " is not in the chord " + chord + ", which has "
                        + chord.notes() + ".");
            }
        }
        double start = sound.beats();
        sound.add(beats, Note.midi(notes));
        steps.add(new Step(chord, start, beats, List.copyOf(notes)));
    }

    /// Adds all chords of a progression.
    ///
    /// @param beats       how long every chord sounds
    /// @param progression the chords
    public void add(double beats, Progression progression) {
        progression.chords().forEach(chord -> add(beats, chord));
    }

    /// Chooses the instrument. Without this, it is a piano. In the window, you can still choose another one.
    public void setInstrument(Instrument instrument) {
        this.instrument = instrument;
        this.sound = soundOf(steps);
    }

    /// Opens the window and plays the music.
    public void show() {
        SwingUtilities.invokeLater(this::openWindow);
    }

    /// The lowest voice plays the root. The others play the rest of the chord, and move as little as possible.
    private List<Note> nextNotes(Chord chord) {
        // Of a chord with four notes, the lowest voice has the root already, so the others need only the other three
        Chord upper = chord.notes().size() > UPPER_VOICES ? Chord.of(chord.notes().subList(1, 4)).orElseThrow() : chord;
        List<Note> before = steps.isEmpty() ? List.of() : steps.getLast().notes();
        List<Note> high = before.size() == UPPER_VOICES + 1
                ? VoiceLeading.smoothest(before.subList(1, before.size()), upper).to()
                : closest(upper);
        Note root = chord.root().inOctave(FIRST_OCTAVE - 1);
        Note low = root.midi() > HIGHEST_LOW_VOICE.midi() ? root.minus(Interval.OCTAVE) : root;
        return Stream.concat(Stream.of(low), high.stream()).toList();
    }

    /// The first chord starts near the C in the middle of the piano: G or higher starts an octave lower.
    private static List<Note> closest(Chord chord) {
        boolean high = chord.root().inOctave(FIRST_OCTAVE).midi() > PitchClass.F_SHARP.inOctave(FIRST_OCTAVE).midi();
        return chord.notes(high ? FIRST_OCTAVE - 1 : FIRST_OCTAVE);
    }

    private SimpleSound soundOf(List<Step> music) {
        SimpleSound made = new SimpleSound(instrument, beatsPerMinute);
        music.forEach(step -> made.add(step.beats(), Note.midi(step.notes())));
        return made;
    }

    List<Step> steps() {
        return List.copyOf(steps);
    }

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        Colors.smooth(g);
        g.setColor(Colors.BACKGROUND);
        g.fillRect(0, 0, width, height);
        Wheel place = Wheel.in(width, height);
        boolean click = clicked != null;
        wheel.draw(g, place.x, place.y, place.radius, steps, beat, clicked);
        double left = width * 0.5;
        Rectangle2D area = new Rectangle2D.Double(left, 24, width - left - 20, height - 48);
        List<Integer> down = click ? clickedSound.notesAt(clickedSound.beat()) : sound.notesAt(beat);
        PianoRoll.draw(g, area, steps, beat, down);
    }

    /// Where the wheel is in a picture of this size.
    private record Wheel(double x, double y, double radius) {

        static Wheel in(int width, int height) {
            return new Wheel(width * 0.245, height / 2.0, Math.min(width * 0.23, height * 0.47));
        }
    }

    private void click(int x, int y, int width, int height) {
        Wheel place = Wheel.in(width, height);
        Optional<Chord> chord = wheel.chordAt(x, y, place.x, place.y, place.radius);
        chord.ifPresent(found -> {
            stop();
            clicked = found;
            clickedSound = new SimpleSound(instrument, beatsPerMinute);
            clickedSound.add(CLICK_BEATS, Note.midi(closest(found)));
            clickedSound.start();
        });
    }

    private void stop() {
        sound.stop();
        if (clickedSound != null) {
            clickedSound.stop();
        }
        clicked = null;
    }

    /// What is in the window, above the buttons.
    JPanel picture() {
        JPanel picture = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                if (clicked != null && !clickedSound.isPlaying()) {
                    clicked = null;
                }
                // Before the first beat, nothing sounds yet
                double beat = sound.beat() > 0 ? sound.beat() : BEFORE_THE_START;
                draw(copy, getWidth(), getHeight(), beat);
                copy.dispose();
            }
        };
        picture.setPreferredSize(new Dimension(1120, 560));
        picture.getAccessibleContext().setAccessibleName(title);
        picture.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                click(event.getX(), event.getY(), picture.getWidth(), picture.getHeight());
            }
        });
        return picture;
    }

    private void openWindow() {
        JPanel picture = picture();
        JButton play = new JButton("Play again");
        play.addActionListener(event -> {
            stop();
            sound.start();
        });
        JButton stop = new JButton("Stop");
        stop.addActionListener(event -> stop());
        JComboBox<Instrument> instruments = new JComboBox<>(Instrument.values());
        instruments.setSelectedItem(instrument);
        instruments.addActionListener(event -> {
            boolean playing = sound.isPlaying();
            stop();
            setInstrument((Instrument) instruments.getSelectedItem());
            if (playing) {
                sound.start();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        Stream.of(play, stop, instruments, new JLabel("Click a chord to hear it")).forEach(buttons::add);

        JFrame window = new JFrame(title);
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.add(picture, BorderLayout.CENTER);
        window.add(buttons, BorderLayout.SOUTH);
        window.pack();
        window.setLocationRelativeTo(null);
        Timer timer = new Timer(MILLIS_PER_PICTURE, event -> picture.repaint());
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                timer.stop();
                stop();
            }
        });
        window.setVisible(true);
        timer.start();
        // Opening the synthesizer takes a moment, so the window doesn't wait for it
        SimpleSound first = sound;
        Thread.ofPlatform().daemon().name("jquanta-first-sound").start(first::start);
    }
}
