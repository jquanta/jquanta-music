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
import java.util.Objects;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SheetMusic;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Arpeggio;
import jquanta.music.Chord;
import jquanta.music.Direction;
import jquanta.music.Interval;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;
import jquanta.music.VoiceLeading;

/// The music of an animation, and the window that plays it. What you see in the window is a [Picture].
final class Player implements Turns.Piece {

    /// How many voices play above the lowest one, if you don't choose the notes yourself.
    private static final int UPPER_VOICES = 3;
    /// The root of the first chord is in this octave.
    private static final int FIRST_OCTAVE = 4;
    /// The lowest voice stays below the others, so it goes no higher than this.
    private static final Note HIGHEST_LOW_VOICE = PitchClass.E_FLAT.inOctave(3);
    /// The other voices go no higher than this.
    private static final Note HIGHEST_VOICE = PitchClass.C.inOctave(6);
    /// A chord that you click sounds this many beats.
    private static final double CLICK_BEATS = 2;
    private static final int MILLIS_PER_PICTURE = 16;
    private static final double BEFORE_THE_START = -1;
    /// All windows of a program share these.
    static final Turns TURNS = new Turns();

    private final String title;
    private final double beatsPerMinute;
    private final Picture picture;
    private final List<Step> steps = new ArrayList<>();
    /// Notes that sound together with the chords, such as a melody.
    private final List<Extra> extras = new ArrayList<>();
    /// The same music, for two hands.
    private final Score score = new Score();
    /// The key of the sheet music, or null if nobody wants to see it.
    private Scale scoreKey;
    /// What is in the window of the sheet music, or null.
    private JComponent paper;
    /// The last notes of all voices, from low to high. The next chord goes on from here.
    private List<Note> voices = List.of();

    private Instrument instrument = Instrument.PIANO;
    private Direction direction = Direction.ANY;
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
        List<Note> notes = nextNotes(chord);
        double start = end();
        addStep(beats, chord, notes);
        score.addLeft(start, beats, notes.subList(0, 1));
        score.addRight(start, beats, notes.subList(1, notes.size()));
    }

    void add(double beats, Chord chord, List<Note> notes) {
        double start = end();
        addStep(beats, chord, notes);
        score.addByHeight(start, beats, notes);
    }

    private void addStep(double beats, Chord chord, List<Note> notes) {
        check(chord, notes);
        double start = end();
        sound.addAt(start, beats, Note.midi(notes));
        steps.add(new Step(chord, start, beats, List.copyOf(notes)));
        voices = List.copyOf(notes);
    }

    private static void check(Chord chord, List<Note> notes) {
        for (Note note : notes) {
            if (!chord.hasSoundOf(note.pitchClass())) {
                throw new IllegalArgumentException("The note " + note + " is not in the chord " + chord + ", which has "
                        + chord.notes() + ".");
            }
        }
    }

    /// Where the next chord comes.
    private double end() {
        return steps.isEmpty() ? 0 : steps.getLast().end();
    }

    /// The lowest voice plays the root all the time. The others play one after another, with the lowest of them an octave higher
    /// as the last one.
    void addArpeggio(double beats, Chord chord, Arpeggio arpeggio) {
        List<Note> notes = nextNotes(chord);
        List<Note> broken = new ArrayList<>(notes.subList(1, notes.size()));
        broken.add(broken.getFirst().plus(Interval.OCTAVE));
        addArpeggio(beats, chord, notes.subList(0, 1), broken.stream().distinct().sorted().toList(), arpeggio);
        voices = notes;
    }

    void addArpeggio(double beats, Chord chord, List<Note> held, List<Note> broken, Arpeggio arpeggio) {
        if (broken.isEmpty()) {
            throw new IllegalArgumentException("An arpeggio needs notes that sound one after another.");
        }
        check(chord, broken);
        double start = end();
        addStep(beats, chord, held);
        score.addLeft(start, beats, held);
        List<Note> order = arpeggio.order(broken);
        // If it comes back, the held notes start alone. So these and four notes up and back fill a bar of eight short notes
        int alone = arpeggio.comesBack() ? 1 : 0;
        double each = beats / (alone + order.size());
        for (int i = 0; i < order.size(); i++) {
            double from = start + (alone + i) * each;
            double length = i == order.size() - 1 ? start + beats - from : each;
            addExtra(from, length, List.of(order.get(i)));
            score.addRight(from, length, List.of(order.get(i)));
        }
        voices = List.of();
    }

    /// Adds notes that sound together with the chords. The next chord still comes right after the last one.
    void addAt(double start, double beats, List<Note> notes) {
        addExtra(start, beats, notes);
        score.addByHeight(start, beats, notes);
    }

    private void addExtra(double start, double beats, List<Note> notes) {
        sound.addAt(start, beats, Note.midi(notes));
        extras.add(new Extra(start, beats, List.copyOf(notes)));
    }

    /// The sheet music comes along when the window opens.
    void addScore(Scale key) {
        scoreKey = Objects.requireNonNull(key, "Sheet music needs a key, such as Scale.minor(PitchClass.A).");
    }

    SheetMusic sheet(Scale key) {
        return score.sheet(title, beatsPerMinute, key, steps);
    }

    void setDirection(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "Choose a direction, such as DOWN.");
    }

    void setInstrument(Instrument instrument) {
        this.instrument = instrument;
        this.sound = new SimpleSound(instrument, beatsPerMinute);
        steps.forEach(step -> sound.addAt(step.start(), step.beats(), Note.midi(step.notes())));
        extras.forEach(extra -> sound.addAt(extra.start(), extra.beats(), Note.midi(extra.notes())));
    }

    /// The numbers of the notes that sound at this beat.
    List<Integer> notesAt(double beat) {
        return sound.notesAt(beat);
    }

    List<Step> steps() {
        return List.copyOf(steps);
    }

    /// The lowest voice plays the root. The others play the rest of the chord, and move as little as possible.
    private List<Note> nextNotes(Chord chord) {
        List<PitchClass> upper = upperNames(chord);
        Note root = chord.root().inOctave(FIRST_OCTAVE - 1);
        Note low = root.midi() > HIGHEST_LOW_VOICE.midi() ? root.minus(Interval.OCTAVE) : root;
        List<Note> high = voices.size() == UPPER_VOICES + 1
                ? VoiceLeading.smoothest(voices.subList(1, voices.size()), upper, direction).to()
                : start(upper);
        if (high.getFirst().midi() <= low.midi() || high.getLast().midi() > HIGHEST_VOICE.midi()) {
            high = start(upper);
        }
        return Stream.concat(Stream.of(low), high.stream()).toList();
    }

    /// What the voices above the lowest one play. In a chord of four notes or more, the lowest voice has the root already. If
    /// there are still too many notes, musicians leave out the fifth first, because you miss it the least. A major third and an
    /// eleventh clash, so only one of them stays. Of the others, the third, the seventh and the highest one matter most.
    static List<PitchClass> upperNames(Chord chord) {
        if (chord.notes().size() <= UPPER_VOICES) {
            return chord.notes();
        }
        List<Interval> upper = new ArrayList<>(chord.quality().intervals());
        upper.remove(Interval.UNISON);
        if (upper.size() > UPPER_VOICES) {
            upper.remove(Interval.PERFECT_FIFTH);
        }
        if (upper.contains(Interval.MAJOR_THIRD) && upper.contains(Interval.PERFECT_ELEVENTH)) {
            upper.remove(upper.getLast().equals(Interval.PERFECT_ELEVENTH) ? Interval.MAJOR_THIRD : Interval.PERFECT_ELEVENTH);
        }
        while (upper.size() > UPPER_VOICES) {
            upper.remove(2);
        }
        return upper.stream().map(chord.root()::plus).toList();
    }

    /// The first notes of the upper voices. If they go down, they start an octave higher if they can.
    private List<Note> start(List<PitchClass> names) {
        List<Note> notes = closest(names);
        boolean room = notes.getLast().plus(Interval.OCTAVE).midi() <= HIGHEST_VOICE.midi();
        return direction == Direction.DOWN && room ? notes.stream().map(note -> note.plus(Interval.OCTAVE)).toList() : notes;
    }

    /// The first chord starts near the C in the middle of the piano: G or higher starts an octave lower. Every next voice is
    /// above the last one. If there are more voices than names, the names start again.
    private static List<Note> closest(List<PitchClass> names) {
        boolean high = names.getFirst().inOctave(FIRST_OCTAVE).midi() > PitchClass.F_SHARP.inOctave(FIRST_OCTAVE).midi();
        List<Note> notes = new ArrayList<>();
        Note next = names.getFirst().inOctave(high ? FIRST_OCTAVE - 1 : FIRST_OCTAVE);
        for (int voice = 0; voice < UPPER_VOICES; voice++) {
            while (!notes.isEmpty() && next.midi() <= notes.getLast().midi()) {
                next = next.plus(Interval.OCTAVE);
            }
            notes.add(next);
            PitchClass name = names.get((voice + 1) % names.size());
            next = name.inOctave(next.octave());
        }
        return notes;
    }

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        Colors.smooth(g);
        g.setColor(Colors.BACKGROUND);
        g.fillRect(0, 0, width, height);
        List<Integer> down = clicked != null ? clickedSound.notesAt(clickedSound.beat()) : notesAt(beat);
        picture.draw(g, width, height, new Moment(steps, beat, clicked, down, extras));
    }

    private void click(int x, int y, int width, int height) {
        picture.chordAt(x, y, width, height, steps).ifPresent(found -> {
            stop();
            TURNS.take(this);
            clicked = found;
            clickedSound = new SimpleSound(instrument, beatsPerMinute);
            clickedSound.add(CLICK_BEATS, Note.midi(closest(found.notes())));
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

    /// Plays the music without a window, and waits until it is over.
    void play() {
        sound.play();
    }

    /// Opens the window and plays the music, or waits until the music of another window is over.
    void show() {
        // If something doesn't fit on paper, you see it in your own program, and not in the window
        paper = scoreKey == null ? null : sheet(scoreKey).panel(this::beatOnPaper);
        SwingUtilities.invokeLater(() -> TURNS.ask(this));
    }

    /// Before the first beat and after the last one, no note on paper is red.
    private double beatOnPaper() {
        return sound.isPlaying() && sound.beat() > 0 ? sound.beat() : BEFORE_THE_START;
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

    /// The window with the sheet music. It has no sound of its own: it follows the music of the animation.
    private JFrame scoreWindow(JFrame animation) {
        JFrame window = new JFrame(title + " (sheet music)");
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.add(paper);
        window.pack();
        Score.place(animation, window);
        window.setVisible(true);
        return window;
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
        JFrame scoreWindow = paper == null ? null : scoreWindow(window);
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
                if (scoreWindow != null) {
                    scoreWindow.dispose();
                }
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
