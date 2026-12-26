package jquanta.music.pieces;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jquanta.music.Note;
import jquanta.music.PitchClass;

/// Makes a tune of your own out of a few short parts, and a plan that tells which part comes when.
///
/// ```
/// Tune tune = new Tune("My tune", 80);
/// tune.addPart("A", "A A B2 | A A B2");
/// tune.addPart("B", "E C E F | E E/C/ B,2");
/// tune.setPlan("ABBA");
/// Piece piece = tune.piece();
/// ```
///
/// Every bar has 4 beats, with a `|` between two bars. You write the notes like this:
///
/// | Sign | What it is |
/// |---|---|
/// | `C` | The C in the middle of the piano, for 1 beat |
/// | `c` | The same, one octave higher |
/// | `C,` | The same, one octave lower |
/// | `C2` | A note of 2 beats |
/// | `C/` | A note of half a beat |
/// | `z` | Silence |
///
/// This is a part of abc. The page docs/add_a_piece.md has more signs.
public final class Tune {

    private static final int BEATS_IN_A_BAR = 4;

    private final String title;
    private final int beatsPerMinute;
    private final Map<String, String> parts = new LinkedHashMap<>();
    private List<PitchClass> allowed = List.of();
    private String plan;

    /// Starts without any notes.
    ///
    /// @param beatsPerMinute how fast it goes, from 20 to 400
    public Tune(String title, int beatsPerMinute) {
        if (beatsPerMinute < 20 || beatsPerMinute > 400) {
            throw new IllegalArgumentException("Choose a tempo from 20 to 400 beats in a minute, not " + beatsPerMinute + ".");
        }
        this.title = title;
        this.beatsPerMinute = beatsPerMinute;
    }

    /// Chooses the only notes that you may use, such as "E F A B C". Then you get an error if another one slips in.
    public void setNotes(String names) {
        allowed = Remix.pitchClasses(names);
    }

    /// Adds a part.
    ///
    /// @param letter what you call it: one capital letter, such as "A"
    /// @param notes  one bar or more, such as "A A B2 | A A B2"
    /// @throws IllegalArgumentException if a bar has too many beats or too few, or if there is a sign that isn't a note
    public void addPart(String letter, String notes) {
        if (!letter.matches("[A-Z]")) {
            throw new IllegalArgumentException("Give a part one capital letter, such as A, and not \"" + letter + "\".");
        }
        parts.put(letter, notes.strip().replaceAll("\\s*\\|\\s*$", ""));
        read("Part " + letter, parts.get(letter));
    }

    /// Chooses which part comes when, such as "ABBA". Without a plan, you hear every part once.
    public void setPlan(String letters) {
        if (letters.isEmpty()) {
            throw new IllegalArgumentException("Your plan is empty. Write the letters of your parts, such as \"ABBA\".");
        }
        plan = letters;
    }

    /// The whole tune.
    ///
    /// @throws IllegalArgumentException if there is no part, or if the plan has a letter without a part, or if there is a note
    ///                                  that you didn't choose
    public Piece piece() {
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("Add a part first, such as addPart(\"A\", \"A A B2\").");
        }
        parts.forEach((letter, notes) -> checkNotes(letter, read("Part " + letter, notes)));
        String order = plan == null ? String.join("", parts.keySet()) : plan;
        return read("Your tune", order.chars().mapToObj(c -> {
            String notes = parts.get(String.valueOf((char) c));
            if (notes == null) {
                throw new IllegalArgumentException("Your plan has the letter " + (char) c + ", and there is no part with that name. "
                        + "You have " + String.join(", ", parts.keySet()) + ".");
            }
            return notes;
        }).collect(Collectors.joining(" | ")));
    }

    private void checkNotes(String letter, Piece part) {
        for (TimedNotes moment : part.voices().getFirst().notes()) {
            for (Note note : moment.notes()) {
                if (!allowed.isEmpty() && allowed.stream().noneMatch(note.pitchClass()::soundsLike)) {
                    throw new IllegalArgumentException("Part " + letter + " has the note " + note.pitchClass() + ". You chose only "
                            + allowed.stream().map(PitchClass::toString).collect(Collectors.joining(" ")) + ".");
                }
            }
        }
    }

    private Piece read(String what, String notes) {
        if (notes.isBlank() || notes.contains("\n") || notes.matches(".*[%:\"].*")) {
            throw new IllegalArgumentException(what + ": write notes in one line, such as \"A A B2 | A A B2\".");
        }
        try {
            Piece piece = AbcReader.read("X:1\nT:Tune\nC:You\n%%year " + java.time.Year.now().getValue()
                    + "\n%%genre own\nS:Made with Tune\nM:" + BEATS_IN_A_BAR + "/4\nL:1/4\nQ:1/4=" + beatsPerMinute
                    + "\nV:1 name=\"Tune\"\nK:C\n" + notes + " |]\n");
            if (piece.upbeat() > 0) {
                throw new IllegalArgumentException("every bar needs " + BEATS_IN_A_BAR + " beats, and the first one has fewer.");
            }
            return new Piece(title, piece.composer(), piece.year(), piece.genre(), piece.source(), piece.beatsPerMinute(),
                    piece.meter(), piece.key(), 0, piece.voices());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(what + ": " + e.getMessage().replaceFirst("^Line \\d+: ", "")
                    .replace(" of voice Tune", ""), e);
        }
    }
}
