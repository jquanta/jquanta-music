package jquanta.music.visuals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import jquanta.common.sound.Clef;
import jquanta.common.sound.Loudness;
import jquanta.common.sound.SheetMusic;
import jquanta.music.Note;
import jquanta.music.Scale;
import jquanta.music.ScaleKind;
import jquanta.music.pieces.LoudnessChange;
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
    /// A note or a rest with a fermata has the sign of it, and lasts twice as long, just like in [PieceSound].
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
        staves.forEach((name, voices) -> {
            SheetMusic.Staff staff = sheet.addStaff(named ? name : "", clef(voices));
            // Two voices on one staff often get louder together, and then one sign is enough
            voices.stream().flatMap(voice -> voice.loudness().stream()).distinct().filter(change -> change.start() < end)
                    .forEach(change -> addLoudness(staff, change, quarters));
            for (Voice voice : voices) {
                // One rest is enough for the whole staff, so only the first voice writes them
                boolean first = voice == voices.getFirst();
                for (TimedNotes moment : voice.notes()) {
                    double beats = Math.min(moment.end(), end) - moment.start();
                    if (beats <= 0) {
                        break;
                    }
                    if (moment.isRest() && !first) {
                        continue;
                    }
                    if (moment.isRest()) {
                        staff.addRest(beats * quarters);
                    } else {
                        String[] notes = moment.notes().stream().map(Note::toString).toArray(String[]::new);
                        staff.addAt(moment.start() * quarters, beats * quarters, notes);
                    }
                    if (moment.held() && moment.end() <= end) {
                        staff.hold();
                    }
                }
            }
        });
        if (end < piece.beats()) {
            sheet.noEndLine();
        }
        return sheet;
    }

    private static void addLoudness(SheetMusic.Staff staff, LoudnessChange change, double quarters) {
        Loudness to = Loudness.of(change.to());
        if (change.beats() == 0) {
            staff.setLoudnessAt(change.start() * quarters, to);
        } else {
            staff.changeLoudnessAt(change.start() * quarters, change.beats() * quarters, to);
        }
    }

    private static List<Voice> together(List<Voice> some, List<Voice> others) {
        return Stream.concat(some.stream(), others.stream()).toList();
    }

    /// Such as "Em" for E minor.
    static String name(Scale key) {
        return key.tonic() + (key.kind() == ScaleKind.MAJOR ? "" : "m");
    }

    /// The clef that the file names for the first voice. Without one, or with one that sheet music doesn't have, low voices get a
    /// bass clef, and all others a treble clef.
    private static Clef clef(List<Voice> voices) {
        String named = voices.getFirst().clef();
        for (Clef clef : Clef.values()) {
            if (clef.name().equalsIgnoreCase(named)) {
                return clef;
            }
        }
        double average = voices.stream().flatMap(voice -> voice.notes().stream()).flatMap(moment -> moment.notes().stream())
                .mapToInt(Note::midi).average().orElse(MIDDLE_C);
        return average >= MIDDLE_C - 1 ? Clef.TREBLE : Clef.BASS;
    }
}
