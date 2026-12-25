package jquanta.music.visuals;

import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JFrame;
import jquanta.common.sound.Clef;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;

/// The music of an animation as sheet music for two hands: which notes are on which staff.
final class Score {

    private static final Note MIDDLE_C = PitchClass.C.inOctave(4);
    /// The part of the screen that the sheet music gets at most, below the window with the animation.
    private static final double PART_OF_THE_SCREEN = 0.42;

    private final List<Extra> right = new ArrayList<>();
    private final List<Extra> left = new ArrayList<>();

    void addRight(double start, double beats, List<Note> notes) {
        add(right, start, beats, notes);
    }

    void addLeft(double start, double beats, List<Note> notes) {
        add(left, start, beats, notes);
    }

    /// The right hand gets the C in the middle of the piano and everything above it, and the left hand the rest.
    void addByHeight(double start, double beats, List<Note> notes) {
        Predicate<Note> low = note -> note.midi() < MIDDLE_C.midi();
        addLeft(start, beats, notes.stream().filter(low).toList());
        addRight(start, beats, notes.stream().filter(low.negate()).toList());
    }

    private static void add(List<Extra> hand, double start, double beats, List<Note> notes) {
        if (!notes.isEmpty()) {
            hand.add(new Extra(start, beats, List.copyOf(notes)));
        }
    }

    /// Writes everything on paper, with the name of every chord above it.
    SheetMusic sheet(String title, double beatsPerMinute, Scale key, List<Step> steps) {
        SheetMusic sheet = new SheetMusic(title, beatsPerMinute);
        sheet.setKey(PieceSheet.name(key));
        write(sheet.addStaff(Clef.TREBLE), right);
        write(sheet.addStaff(Clef.BASS), left);
        steps.forEach(step -> sheet.addText(step.start(), step.chord().toString()));
        return sheet;
    }

    private static void write(SheetMusic.Staff staff, List<Extra> hand) {
        for (Extra part : hand) {
            staff.addAt(part.start(), part.beats(), part.notes().stream().map(Note::toString).toArray(String[]::new));
        }
    }

    /// Puts the two windows below each other, in the middle of the screen. If they don't fit, both get smaller.
    static void place(JFrame animation, JFrame score) {
        GraphicsConfiguration screen = animation.getGraphicsConfiguration();
        Rectangle all = screen.getBounds();
        Insets taken = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        Rectangle free = new Rectangle(all.x + taken.left, all.y + taken.top, all.width - taken.left - taken.right,
                all.height - taken.top - taken.bottom);
        List<Rectangle> places = places(free, animation.getSize(), score.getSize());
        animation.setBounds(places.getFirst());
        score.setBounds(places.getLast());
    }

    static List<Rectangle> places(Rectangle free, Dimension animation, Dimension score) {
        int low = Math.min(score.height, (int) (free.height * PART_OF_THE_SCREEN));
        int high = Math.min(animation.height, free.height - low);
        int width = Math.min(free.width, Math.max(animation.width, score.width));
        int x = free.x + (free.width - width) / 2;
        int y = free.y + (free.height - high - low) / 2;
        return List.of(new Rectangle(x, y, width, high), new Rectangle(x, y + high, width, low));
    }
}
