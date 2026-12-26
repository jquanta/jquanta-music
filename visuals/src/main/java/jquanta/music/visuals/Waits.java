package jquanta.music.visuals;

import java.util.Map;
import java.util.TreeMap;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/// Where everybody waits at a fermata, and how long. So a beat on paper can sound later than you think.
///
/// @param byBeat how many beats everybody waits, by the beat on paper at which the note with the fermata is over
record Waits(TreeMap<Double, Double> byBeat) {

    static Waits of(Piece piece) {
        TreeMap<Double, Double> waits = new TreeMap<>();
        for (Voice voice : piece.voices()) {
            voice.notes().stream().filter(TimedNotes::held).forEach(n -> waits.merge(rounded(n.end()), n.beats(), Math::max));
        }
        return new Waits(waits);
    }

    /// When this beat on paper sounds. A note that ends at a fermata is longer, and the next one is later.
    double sounding(double written) {
        return written + byBeat.headMap(rounded(written), true).values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /// Which beat on paper you hear now. During a fermata, it stands still.
    double written(double sounding) {
        double waited = 0;
        for (Map.Entry<Double, Double> wait : byBeat.entrySet()) {
            double ends = wait.getKey();
            if (sounding < ends + waited) {
                break;
            }
            waited += Math.min(wait.getValue(), sounding - ends - waited);
        }
        return sounding - waited;
    }

    /// Two voices can reach the same beat along another way, with a tiny difference.
    static double rounded(double beat) {
        return Math.rint(beat * 1e6) / 1e6;
    }
}
