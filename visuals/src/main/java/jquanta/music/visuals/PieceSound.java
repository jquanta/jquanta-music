package jquanta.music.visuals;

import java.util.function.ToIntBiFunction;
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

    private static final double TINY = 1e-6;

    private PieceSound() {
    }

    /// All voices of the piece, on one instrument.
    ///
    /// A note with a fermata sounds twice as long as it is written, and all voices wait for it. How long it really is, players
    /// decide themselves.
    public static SimpleSound of(Piece piece, Instrument instrument) {
        return from(0, piece, instrument, (voice, moment) -> loudness(voice, moment.start()));
    }

    /// The piece from a beat that you choose. A note that sounds already at that beat starts there.
    ///
    /// @param beat  a beat on paper, so without the time that everybody waits
    /// @param touch how loud every note is, from 1 to 127, or 0 if you don't want to hear it
    static SimpleSound from(double beat, Piece piece, Instrument instrument, ToIntBiFunction<Voice, TimedNotes> touch) {
        Waits waits = Waits.of(piece);
        double first = waits.sounding(beat);
        SimpleSound sound = new SimpleSound(instrument, piece.beatsPerMinute());
        for (Voice voice : piece.voices()) {
            for (TimedNotes moment : voice.notes()) {
                double start = Math.max(first, waits.sounding(moment.start()));
                double end = waits.sounding(moment.end());
                int loudness = moment.isRest() ? 0 : touch.applyAsInt(voice, moment);
                if (loudness > 0 && end - start > TINY) {
                    sound.setLoudness(loudness);
                    sound.addAt(start - first, end - start, Note.midi(moment.notes()));
                }
            }
        }
        // It lasts just as long if some notes are silent
        double silence = waits.sounding(piece.beats()) - first - sound.beats();
        if (silence > TINY) {
            sound.addRest(silence);
        }
        return sound;
    }

    /// How loud a note is that starts at this beat, from 1 to 127. Halfway from soft to loud, it is in between.
    static int loudness(Voice voice, double beat) {
        double now = Loudness.MEDIUM_LOUD.number();
        for (LoudnessChange change : voice.loudness()) {
            if (Waits.rounded(change.start()) > Waits.rounded(beat)) {
                break;
            }
            double part = change.beats() == 0 ? 1 : Math.min(1, (beat - change.start()) / change.beats());
            now += part * (Loudness.of(change.to()).number() - now);
        }
        return (int) Math.round(now);
    }
}
