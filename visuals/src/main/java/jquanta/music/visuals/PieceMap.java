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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.Loudness;
import jquanta.common.sound.SimpleSound;
import jquanta.music.pieces.Motif;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/// A map of a whole piece. It shows who plays when, how busy it gets, and how loud. You can take things away, and hear what
/// changes.
///
/// ```
/// PieceMap map = new PieceMap(Pieces.get("classical/beethoven/symphony_7_allegretto"));
/// map.markTune("Viola", 1, 8);   // everywhere where this tune comes back
/// map.show();
/// ```
///
/// Click the name of a voice to switch it off or on. Click in the map to jump to that bar.
public final class PieceMap {

    private static final int MILLIS_PER_PICTURE = 16;

    /// Which notes you hear.
    private enum Part {
        ALL("All notes"), ONLY_MARKED("Only the orange notes"), WITHOUT_MARKED("Without the orange notes");

        private final String words;

        Part(String words) {
            this.words = words;
        }

        @Override
        public String toString() {
            return words;
        }
    }

    private final Piece piece;
    private final Set<Voice> silent = new HashSet<>();
    private List<Motif.Place> marked = List.of();
    private Part part = Part.ALL;
    /// How loud everything is, or null if it follows the signs of the piece.
    private Loudness oneLoudness;
    private Instrument instrument = Instrument.STRINGS;
    private boolean byHeight;
    /// Where the music starts, in beats on paper.
    private double start;
    private boolean shown;

    /// Makes a map of this piece. It plays with the sound of strings, until you choose another instrument.
    public PieceMap(Piece piece) {
        this.piece = Objects.requireNonNull(piece, "A map needs a piece, such as Pieces.get(\"classical/bach/prelude_in_c\").");
    }

    /// Makes a tune orange everywhere in the piece, also when another voice plays it, or when it is higher or lower.
    ///
    /// @param voice    who plays it, such as "Viola"
    /// @param firstBar the bar in which it starts
    /// @param lastBar  the last bar of it
    /// @throws IllegalArgumentException if there is no such voice or bar, or if the voice is silent there
    public void markTune(String voice, int firstBar, int lastBar) {
        mark(Motif.tune(piece, voice, firstBar, lastBar));
    }

    /// Makes a rhythm orange everywhere in the piece. The height of the notes doesn't matter.
    ///
    /// @param voice    who plays it, such as "Viola"
    /// @param firstBar the bar in which it starts
    /// @param lastBar  the last bar of it
    /// @throws IllegalArgumentException if there is no such voice or bar, or if the voice is silent there
    public void markRhythm(String voice, int firstBar, int lastBar) {
        mark(Motif.rhythm(piece, voice, firstBar, lastBar));
    }

    private void mark(Motif motif) {
        checkNotShown();
        List<Motif.Place> places = new ArrayList<>(marked);
        places.addAll(motif.placesIn(piece));
        marked = List.copyOf(places);
    }

    /// Plays only what is orange.
    ///
    /// @throws IllegalStateException if nothing is orange yet
    public void playOnlyMarked() {
        setPart(Part.ONLY_MARKED);
    }

    /// Plays everything but the orange notes.
    ///
    /// @throws IllegalStateException if nothing is orange yet
    public void playWithoutMarked() {
        setPart(Part.WITHOUT_MARKED);
    }

    private void setPart(Part part) {
        checkNotShown();
        if (marked.isEmpty()) {
            throw new IllegalStateException("Nothing is orange yet. Use markTune or markRhythm first.");
        }
        this.part = part;
    }

    /// Switches these voices off.
    ///
    /// @param names their names, such as "Violin 1" and "Viola"
    /// @throws IllegalArgumentException if there is no such voice. The message has the names that you can choose from
    public void mute(String... names) {
        checkNotShown();
        for (String name : names) {
            silent.add(piece.voice(name));
        }
    }

    /// Switches all voices off, except these.
    ///
    /// @param names their names, such as "Violin 1" and "Viola"
    /// @throws IllegalArgumentException if there is no such voice. The message has the names that you can choose from
    public void playOnly(String... names) {
        checkNotShown();
        List<Voice> loud = List.of(names).stream().map(piece::voice).toList();
        silent.addAll(piece.voices());
        loud.forEach(silent::remove);
    }

    /// Makes all notes just as loud, so the piece doesn't get louder or softer anymore.
    public void setOneLoudness(Loudness loudness) {
        checkNotShown();
        oneLoudness = Objects.requireNonNull(loudness, "Choose a loudness, such as Loudness.SOFT.");
    }

    /// Chooses the instrument that plays all the voices.
    public void setInstrument(Instrument instrument) {
        checkNotShown();
        this.instrument = Objects.requireNonNull(instrument, "Choose an instrument, such as Instrument.PIANO.");
    }

    /// Puts all notes in one picture, with the high ones at the top. Without this, every voice has a row of its own.
    public void showByHeight() {
        checkNotShown();
        byHeight = true;
    }

    /// Starts the music at this bar.
    ///
    /// @throws IllegalArgumentException if the piece has no such bar
    public void startAtBar(int bar) {
        checkNotShown();
        if (bar < 1 || bar > piece.bars()) {
            throw new IllegalArgumentException("Choose a bar from 1 to " + piece.bars() + ", not " + bar + ".");
        }
        start = piece.upbeat() + (bar - 1) * piece.meter().beats();
    }

    private void checkNotShown() {
        if (shown) {
            throw new IllegalStateException("The map is open already. Choose everything before you call show, or use the "
                    + "buttons in the window.");
        }
    }

    /// Opens the window and plays the music, or waits until the music of another window is over.
    public void show() {
        checkNotShown();
        shown = true;
        SwingUtilities.invokeLater(() -> Player.TURNS.ask(new Window()));
    }

    /// How loud this note is, from 1 to 127, or 0 if you don't hear it.
    int touch(Voice voice, TimedNotes moment) {
        boolean orange = part != Part.ALL && MapPicture.isMarked(marked, voice, moment);
        if (silent.contains(voice) || part == Part.ONLY_MARKED && !orange || part == Part.WITHOUT_MARKED && orange) {
            return 0;
        }
        return oneLoudness != null ? oneLoudness.number() : PieceSound.loudness(voice, moment.start());
    }

    /// The music from a beat on paper until the end.
    SimpleSound soundFrom(double beat) {
        return PieceSound.from(beat, piece, instrument, this::touch);
    }

    MapPicture picture(int width, int height) {
        return new MapPicture(piece, marked, this::touch, byHeight, width, height);
    }

    /// The map on the screen, with its sound.
    private final class Window implements Turns.Piece {

        private final Waits waits = Waits.of(piece);
        /// Where the sound of now started, or where it starts if nothing sounds.
        private double from = start;
        private SimpleSound sound = soundFrom(start);
        private boolean starting;
        private JFrame frame;

        private double beat() {
            return sound.isPlaying() ? waits.written(waits.sounding(from) + sound.beat()) : from;
        }

        private boolean isPlaying() {
            return starting || sound.isPlaying();
        }

        /// Stops, and remembers where it was. So you can go on from there.
        @Override
        public void stop() {
            from = beat();
            sound.stop();
            if (starting) {
                // The first sound may still open. It stops as soon as it is there, because it is not the sound of now anymore
                starting = false;
                sound = soundFrom(from);
            }
        }

        private void play() {
            Player.TURNS.take(this);
            sound.stop();
            from = from >= piece.beats() - 1e-6 ? 0 : from;
            sound = soundFrom(from);
            sound.start();
        }

        /// Changes what you hear or see. If it plays, it goes on from the same place.
        private void change(Runnable change) {
            boolean playing = isPlaying();
            stop();
            change.run();
            if (playing) {
                play();
            }
            frame.repaint();
        }

        private void click(MouseEvent event, JPanel panel) {
            MapPicture picture = picture(panel.getWidth(), panel.getHeight());
            picture.voiceAt(event.getX(), event.getY()).ifPresent(number -> change(() -> {
                Voice voice = piece.voices().get(number);
                if (!silent.remove(voice)) {
                    silent.add(voice);
                }
            }));
            picture.beatAt(event.getX(), event.getY()).ifPresent(beat -> change(() -> from = beat));
        }

        private JPanel map() {
            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D copy = (Graphics2D) g.create();
                    picture(getWidth(), getHeight()).draw(copy, beat());
                    copy.dispose();
                }
            };
            panel.setPreferredSize(new Dimension(1120, 620));
            panel.getAccessibleContext().setAccessibleName("Map of " + piece.title());
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    click(event, panel);
                }
            });
            return panel;
        }

        private JPanel buttons(JButton play) {
            play.addActionListener(event -> {
                if (isPlaying()) {
                    stop();
                } else {
                    play();
                }
            });
            JButton again = new JButton("From the start");
            again.addActionListener(event -> {
                stop();
                from = 0;
                play();
            });
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
            buttons.add(play);
            buttons.add(again);
            if (!marked.isEmpty()) {
                JComboBox<Part> parts = new JComboBox<>(Part.values());
                parts.setSelectedItem(part);
                parts.addActionListener(event -> change(() -> part = (Part) parts.getSelectedItem()));
                buttons.add(parts);
            }
            Loudness same = oneLoudness == null ? Loudness.MEDIUM_LOUD : oneLoudness;
            JCheckBox loud = new JCheckBox("Loud and soft", oneLoudness == null);
            loud.addActionListener(event -> change(() -> oneLoudness = loud.isSelected() ? null : same));
            buttons.add(loud);
            JCheckBox height = new JCheckBox("Sort by height", byHeight);
            height.addActionListener(event -> {
                byHeight = height.isSelected();
                frame.repaint();
            });
            buttons.add(height);
            buttons.add(new JLabel("Click a name: off or on. Click in the map: jump."));
            return buttons;
        }

        @Override
        public void open() {
            JButton play = new JButton("Stop");
            // As wide as the longest word, so that the other buttons don't move
            play.setPreferredSize(new JButton("Stop  ").getPreferredSize());
            frame = new JFrame(piece.title());
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            JPanel map = map();
            frame.add(map, BorderLayout.CENTER);
            frame.add(buttons(play), BorderLayout.SOUTH);
            frame.pack();
            frame.setLocationRelativeTo(null);
            Timer timer = new Timer(MILLIS_PER_PICTURE, event -> {
                map.repaint();
                play.setText(isPlaying() ? "Stop" : "Play");
                if (!isPlaying()) {
                    Player.TURNS.over(this);
                }
            });
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    timer.stop();
                    stop();
                    Player.TURNS.over(Window.this);
                }
            });
            starting = true;
            frame.setVisible(true);
            timer.start();
            // Opening the synthesizer takes a moment, so the window doesn't wait for it
            SimpleSound first = sound;
            Thread.ofPlatform().daemon().name("jquanta-first-sound").start(() -> {
                first.start();
                SwingUtilities.invokeLater(() -> {
                    starting = false;
                    if (first != sound || !frame.isDisplayable()) {
                        first.stop();
                    }
                });
            });
        }
    }
}
