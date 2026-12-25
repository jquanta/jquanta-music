package jquanta.music.visuals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;
import jquanta.common.sound.Clef;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Note;
import jquanta.music.Scale;
import jquanta.music.ScaleKind;
import jquanta.music.pieces.Piece;
import jquanta.music.pieces.TimedNotes;
import jquanta.music.pieces.Voice;

/// Writes a piece as sheet music, the way musicians read it: `PieceSheet.of(piece).show()`.
///
/// Every voice has a staff of its own. Two voices share one if their names are the same up to the comma, such as "Left hand,
/// high notes" and "Left hand, low notes".
public final class PieceSheet {

    private static final int MIDDLE_C = 60;

    private PieceSheet() {
    }

    /// The whole piece.
    ///
    /// A note with a fermata has the sign of it, and sounds twice as long, just like in [PieceSound]. But sheet music can't wait
    /// at a rest. So above a rest with a fermata, it only says "hold".
    public static SheetMusic of(Piece piece) {
        return of(piece, piece.title(), piece.beats());
    }

    /// Only the first bars, with the upbeat before them. A note that goes on after the last bar stops there. The thick line at the
    /// end is only there if the piece is really over.
    ///
    /// @param bars how many bars, not more than the piece has
    /// @throws IllegalArgumentException if the piece doesn't have so many bars, or if there are none
    public static SheetMusic of(Piece piece, int bars) {
        if (bars < 1 || bars > piece.bars()) {
            throw new IllegalArgumentException("Choose from 1 to " + piece.bars() + " bars, not " + bars + ".");
        }
        String title = piece.title() + (bars == 1 ? ", bar 1" : ", bars 1 to " + bars);
        return of(piece, title, Math.min(piece.beats(), piece.upbeat() + bars * piece.meter().beats()));
    }

    private static SheetMusic of(Piece piece, String title, double end) {
        // A piece counts in the beats of its meter, and sheet music in quarter notes
        double quarters = 4.0 / piece.meter().beatNote();
        SheetMusic sheet = new SheetMusic(title, piece.beatsPerMinute() * quarters);
        sheet.setTime(piece.meter().beats(), piece.meter().beatNote());
        sheet.setKey(name(piece.key()));
        sheet.setUpbeat(piece.upbeat() * quarters);

        Map<String, List<Voice>> staves = new LinkedHashMap<>();
        for (Voice voice : piece.voices()) {
            staves.merge(voice.name().replaceAll(",.*", ""), List.of(voice), PieceSheet::together);
        }
        // A piano has no names before its staves, and one player doesn't need a name either
        boolean named = staves.size() > 1 && !staves.keySet().stream().allMatch(name -> name.endsWith(" hand"));
        // Often all voices have the fermata, but the word comes only once
        TreeSet<Double> heldRests = new TreeSet<>();
        staves.forEach((name, voices) -> {
            SheetMusic.Staff staff = sheet.addStaff(named ? name : "", clef(voices));
            for (Voice voice : voices) {
                for (TimedNotes moment : voice.notes()) {
                    double beats = Math.min(moment.end(), end) - moment.start();
                    if (beats <= 0) {
                        break;
                    }
                    boolean held = moment.held() && moment.end() <= end;
                    if (!moment.isRest()) {
                        String[] notes = moment.notes().stream().map(Note::toString).toArray(String[]::new);
                        staff.addAt(moment.start() * quarters, beats * quarters, notes);
                        if (held) {
                            staff.hold();
                        }
                    } else if (held) {
                        heldRests.add(moment.start() * quarters);
                    }
                }
            }
            if (staff.beats() < end * quarters) {
                staff.addRest(end * quarters - staff.beats());
            }
        });
        heldRests.forEach(beat -> sheet.addText(beat, "hold"));
        if (end < piece.beats()) {
            sheet.noEndLine();
        }
        return sheet;
    }

    private static List<Voice> together(List<Voice> some, List<Voice> others) {
        return Stream.concat(some.stream(), others.stream()).toList();
    }

    /// Such as "Em" for E minor.
    private static String name(Scale key) {
        return key.tonic() + (key.kind() == ScaleKind.MAJOR ? "" : "m");
    }

    /// Low voices get a bass clef, and all others a treble clef. Sheet music doesn't have the clef of the viola.
    private static Clef clef(List<Voice> voices) {
        double average = voices.stream().flatMap(voice -> voice.notes().stream()).flatMap(moment -> moment.notes().stream())
                .mapToInt(Note::midi).average().orElse(MIDDLE_C);
        return average >= MIDDLE_C - 1 ? Clef.TREBLE : Clef.BASS;
    }
}
