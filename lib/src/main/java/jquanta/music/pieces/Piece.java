package jquanta.music.pieces;

import java.util.List;
import java.util.stream.Collectors;
import jquanta.music.Scale;

/// A piece of music, with everything that you need to play it.
///
/// It doesn't know how it was written down. [AbcReader] makes one from a text, and another reader could do the same with
/// another kind of file. All times are in beats, and the lower number of the meter tells which note is one beat.
///
/// @param title          its name
/// @param composer       who made it, or "Traditional" if nobody knows
/// @param year           the year in which it was finished or first printed. For a folk song or a very old piece: the year of a book that has it
/// @param genre          the kind of music, in small letters, such as "classical" or "folk"
/// @param source         where the notes come from
/// @param beatsPerMinute how fast it goes
/// @param meter          how many beats are in a bar
/// @param key            the scale that it uses most
/// @param upbeat         how many beats come before the first whole bar. Often this is 0
/// @param voices         who plays what
public record Piece(String title, String composer, int year, String genre, String source, double beatsPerMinute, Meter meter,
                    Scale key, double upbeat, List<Voice> voices) {

    /// Makes a copy of the voices, so that nobody can change them.
    public Piece {
        if (voices.isEmpty()) {
            throw new IllegalArgumentException("A piece needs one voice or more.");
        }
        voices = List.copyOf(voices);
    }

    /// How long the piece is, in beats.
    public double beats() {
        return voices.getFirst().notes().getLast().end();
    }

    /// How many bars it has. An upbeat doesn't count.
    public int bars() {
        return (int) Math.ceil((beats() - upbeat) / meter.beats());
    }

    /// The voice with this name, such as "Viola".
    ///
    /// @throws IllegalArgumentException if there is no such voice. The message has the names that you can choose from
    public Voice voice(String name) {
        return voices.stream().filter(voice -> voice.name().equalsIgnoreCase(name.strip())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no voice with the name \"" + name + "\". Choose one of "
                        + voices.stream().map(Voice::name).collect(Collectors.joining(", ")) + "."));
    }

    /// What a voice starts to play in one bar.
    ///
    /// @param voice  one of the voices of this piece
    /// @param number the number of the bar. The first whole bar is 1, and an upbeat is 0
    public List<TimedNotes> bar(Voice voice, int number) {
        double start = upbeat + (number - 1) * meter.beats();
        double tiny = 1e-6;
        return voice.notes().stream()
                .filter(n -> n.start() > start - tiny && n.start() < start + meter.beats() - tiny).toList();
    }
}
