package jquanta.music.visuals;

import java.util.List;
import java.util.Optional;
import jquanta.music.Chord;

/// Everything that a picture shows at one moment.
///
/// @param steps   the music
/// @param beat    the beat of now
/// @param clicked a chord that somebody clicked, which goes before the music. It can be null
/// @param down    the numbers of the notes that sound now
record Moment(List<Step> steps, double beat, Chord clicked, List<Integer> down) {

    /// The chord that sounds now, or nothing.
    Optional<Chord> chord() {
        return clicked != null ? Optional.of(clicked)
                : steps.stream().filter(step -> step.soundsAt(beat)).map(Step::chord).findFirst();
    }
}
