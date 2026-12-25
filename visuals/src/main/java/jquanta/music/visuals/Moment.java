package jquanta.music.visuals;

import java.util.List;
import java.util.Optional;
import jquanta.music.Chord;
import jquanta.music.Note;

/// Everything that a picture shows at one moment.
///
/// @param steps   the music
/// @param beat    the beat of now
/// @param clicked a chord that somebody clicked, which goes before the music. It can be null
/// @param down    the numbers of the notes that sound now
/// @param extras  the notes that sound together with the chords
record Moment(List<Step> steps, double beat, Chord clicked, List<Integer> down, List<Extra> extras) {

    /// The chord that sounds now, or nothing.
    Optional<Chord> chord() {
        return clicked != null ? Optional.of(clicked)
                : steps.stream().filter(step -> step.soundsAt(beat)).map(Step::chord).findFirst();
    }

    /// The extra notes that sound now.
    List<Note> melody() {
        return clicked != null ? List.of()
                : extras.stream().filter(extra -> extra.soundsAt(beat)).flatMap(extra -> extra.notes().stream()).toList();
    }
}
