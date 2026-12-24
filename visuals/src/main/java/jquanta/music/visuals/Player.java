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
import java.util.ArrayList;
import java.util.List;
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
import jquanta.music.VoiceLeading;

/// The music of an animation, and the window that plays it. What you see in the window is a [Picture].
final class Player implements Turns.Piece {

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
    /// All windows of a program share these.
    private static final Turns TURNS = new Turns();

    private final String title;
    private final double beatsPerMinute;
    private final Picture picture;
    private final List<Step> steps = new ArrayList<>();

    private Instrument instrument = Instrument.PIANO;
    private SimpleSound sound;
    /// A chord that somebody clicked, and its sound.
    private Chord clicked;
    private SimpleSound clickedSound;
    /// The window is open, but the first sound isn't there yet.
    private boolean starting;

    Player(String title, double beatsPerMinute, Picture picture) {
        this.title = title;
        this.beatsPerMinute = beatsPerMinute;
        this.picture = picture;
        this.sound = new SimpleSound(instrument, beatsPerMinute);
    }

    void add(double beats, Chord chord) {
        add(beats, chord, nextNotes(chord));
    }

    void add(double beats, Chord chord, List<Note> notes) {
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

    void setInstrument(Instrument instrument) {
        this.instrument = instrument;
        this.sound = new SimpleSound(instrument, beatsPerMinute);
        steps.forEach(step -> sound.add(step.beats(), Note.midi(step.notes())));
    }

    List<Step> steps() {
        return List.copyOf(steps);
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

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        Colors.smooth(g);
        g.setColor(Colors.BACKGROUND);
        g.fillRect(0, 0, width, height);
        List<Integer> down = clicked != null ? clickedSound.notesAt(clickedSound.beat()) : sound.notesAt(beat);
        picture.draw(g, width, height, new Moment(steps, beat, clicked, down));
    }

    private void click(int x, int y, int width, int height) {
        picture.chordAt(x, y, width, height, steps).ifPresent(found -> {
            stop();
            TURNS.take(this);
            clicked = found;
            clickedSound = new SimpleSound(instrument, beatsPerMinute);
            clickedSound.add(CLICK_BEATS, Note.midi(closest(found)));
            clickedSound.start();
        });
    }

    @Override
    public void stop() {
        sound.stop();
        if (clickedSound != null) {
            clickedSound.stop();
        }
        clicked = null;
    }

    /// Opens the window and plays the music, or waits until the music of another window is over.
    void show() {
        SwingUtilities.invokeLater(() -> TURNS.ask(this));
    }

    private boolean isPlaying() {
        return starting || sound.isPlaying() || clicked != null && clickedSound.isPlaying();
    }

    /// What is in the window, above the buttons.
    JPanel panel() {
        JPanel panel = new JPanel() {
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
        panel.setPreferredSize(new Dimension(1120, 560));
        panel.getAccessibleContext().setAccessibleName(title);
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                click(event.getX(), event.getY(), panel.getWidth(), panel.getHeight());
            }
        });
        return panel;
    }

    @Override
    public void open() {
        JPanel panel = panel();
        JButton play = new JButton("Play again");
        play.addActionListener(event -> {
            stop();
            TURNS.take(this);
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
        window.add(panel, BorderLayout.CENTER);
        window.add(buttons, BorderLayout.SOUTH);
        window.pack();
        window.setLocationRelativeTo(null);
        Timer timer = new Timer(MILLIS_PER_PICTURE, event -> {
            panel.repaint();
            if (!isPlaying()) {
                TURNS.over(this);
            }
        });
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                timer.stop();
                stop();
                TURNS.over(Player.this);
            }
        });
        starting = true;
        window.setVisible(true);
        timer.start();
        // Opening the synthesizer takes a moment, so the window doesn't wait for it
        SimpleSound first = sound;
        Thread.ofPlatform().daemon().name("jquanta-first-sound").start(() -> {
            first.start();
            SwingUtilities.invokeLater(() -> {
                starting = false;
                if (!window.isDisplayable()) {
                    stop();
                }
            });
        });
    }
}
