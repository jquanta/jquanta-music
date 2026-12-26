package jquanta.music.visuals;

import java.util.TreeMap;
import jquanta.common.sound.Instrument;
import jquanta.common.sound.Loudness;
import jquanta.common.sound.SimpleSound;
import jquanta.music.Note;
import jquanta.music.pieces.LoudnessChange;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/// Makes sound from a whole piece: `PieceSound.of(piece, Instrument.PIANO).play()`.
public final class PieceSound {

    private PieceSound() {
    }

    /// All voices of the piece, on one instrument.
    ///
    /// A note with a fermata sounds twice as long as it is written, and all voices wait for it. How long it really is, players
    /// decide themselves.
    public static SimpleSound of(Piece piece, Instrument instrument) {
        // At which beat does everybody wait, and how long?
        TreeMap<Double, Double> waits = new TreeMap<>();
        for (Voice voice : piece.voices()) {
            voice.notes().stream().filter(TimedNotes::held).forEach(n -> waits.merge(rounded(n.end()), n.beats(), Math::max));
        }
        SimpleSound sound = new SimpleSound(instrument, piece.beatsPerMinute());
        for (Voice voice : piece.voices()) {
            for (TimedNotes moment : voice.notes()) {
                double start = withWaits(moment.start(), waits);
                double end = withWaits(moment.end(), waits);
                if (!moment.isRest()) {
                    sound.setLoudness(loudness(voice, moment.start()));
                    sound.addAt(start, end - start, Note.midi(moment.notes()));
                }
            }
        }
        return sound;
    }

    /// How loud a note is that starts at this beat, from 1 to 127. Halfway from soft to loud, it is in between.
    private static int loudness(Voice voice, double beat) {
        double now = Loudness.MEDIUM_LOUD.number();
        for (LoudnessChange change : voice.loudness()) {
            if (rounded(change.start()) > rounded(beat)) {
                break;
            }
            double part = change.beats() == 0 ? 1 : Math.min(1, (beat - change.start()) / change.beats());
            now += part * (Loudness.of(change.to()).number() - now);
        }
        return (int) Math.round(now);
    }

    /// When this beat sounds, if everybody waits at the fermatas. A note that ends at a fermata is longer, and the next one is
    /// later.
    private static double withWaits(double beat, TreeMap<Double, Double> waits) {
        return beat + waits.headMap(rounded(beat), true).values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /// Two voices can reach the same beat along another way, with a tiny difference.
    private static double rounded(double beat) {
        return Math.rint(beat * 1e6) / 1e6;
    }
}
