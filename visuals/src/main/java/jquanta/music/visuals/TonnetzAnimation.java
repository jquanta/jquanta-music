package jquanta.music.visuals;

import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JPanel;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Arpeggio;
import jquanta.music.Chord;
import jquanta.music.Direction;
import jquanta.music.Note;
import jquanta.music.Progression;
import jquanta.music.Scale;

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

    /// Adds a chord as an arpeggio, which is also called a broken chord: its notes sound one after another, and the lowest one
    /// sounds all the time. Java chooses the notes. The last one is the first one again, an octave higher. Of a chord with many
    /// notes, Java leaves out some.
    ///
    /// ```
    /// map.addArpeggio(4, Chord.minor(PitchClass.A), Arpeggio.UP_AND_DOWN);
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

    /// Adds notes at a beat that you choose, so a melody can sound at the same time as the chords. Their
    /// dots on the map get bigger, so you can follow them. The walk doesn't change.
    ///
    /// ```
    /// map.add(4, Chord.minor(PitchClass.A));
    /// map.addAt(0, 1, PitchClass.A.inOctave(5));
    /// map.addAt(1, 3, PitchClass.C.inOctave(6));
    /// ```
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

    /// Shows the music as sheet music too, in a window of its own below this one. The notes that sound are red. It opens with
    /// [#show()], and has the names of the chords above it. An arpeggio has the left hand on the lower staff, and the right hand on
    /// the upper one. It is always in 4/4: four beats in a bar.
    ///
    /// ```
    /// map.addScore(Scale.minor(PitchClass.A));
    /// ```
    ///
    /// Not every length fits on paper: 0.3 beats doesn't, for example. Then [#show()] gives an [IllegalArgumentException] that
    /// tells you why.
    ///
    /// @param key the key, for the sharps or flats at the start of every line
    public void addScore(Scale key) {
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

    SheetMusic sheet(Scale key) {
        return player.sheet(key);
    }

    JPanel panel() {
        return player.panel();
    }

    /// The numbers of the notes that sound at this beat.
    List<Integer> notesAt(double beat) {
        return player.notesAt(beat);
    }

    /// Draws everything as it is at this beat.
    void draw(Graphics2D g, int width, int height, double beat) {
        player.draw(g, width, height, beat);
    }
}
