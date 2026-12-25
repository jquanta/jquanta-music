package jquanta.music.visuals;

import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JPanel;
import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.Direction;
import jquanta.music.Note;
import jquanta.music.Progression;

/// Plays chords, and shows how they walk over the map of notes that Leonhard Euler drew in 1739. Musicians call it the
/// *Tonnetz*, which is German for a net of tones. It takes three steps: create it, add chords, show it.
///
/// ```
/// TonnetzAnimation map = new TonnetzAnimation("A walk", 90);
/// map.add(2, Chord.major(PitchClass.C));
/// map.add(2, Chord.minor(PitchClass.E));
/// map.show();
/// ```
///
/// Every dot is a note, and every triangle is a chord: a major one points up, and a minor one points down. Two triangles with
/// a common side have two notes in common. Click a triangle to hear it.
///
/// A step to the right is a perfect fifth, and a step up to the right is a major third. The map goes on forever, so each note
/// is on it many times. The walk always takes the closest one.
public final class TonnetzAnimation {

    private final Player player;

    /// Makes an animation without chords.
    ///
    /// @param title          the text above the window
    /// @param beatsPerMinute how fast it goes
    /// @throws IllegalArgumentException if the number of beats is not between 10 and 500
    public TonnetzAnimation(String title, double beatsPerMinute) {
        this.player = new Player(title, beatsPerMinute, new Tonnetz());
    }

    /// Adds a chord after everything that is there already. Only major and minor chords are triangles on the map. A chord of
    /// four notes, such as G7, is at the triangle of its first three. Another chord sounds, but has no place.
    ///
    /// @param beats how long it sounds
    /// @param chord the chord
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

    /// Opens the window and plays the music. If another window plays, it waits until that music is over.
    public void show() {
        player.show();
    }

    JPanel panel() {
        return player.panel();
    }

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        player.draw(g, width, height, beat);
    }
}
