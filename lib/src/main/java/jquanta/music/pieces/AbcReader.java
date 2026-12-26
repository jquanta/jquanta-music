package jquanta.music.pieces;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jquanta.music.Accidental;
import jquanta.music.Letter;
import jquanta.music.Note;
import jquanta.music.PitchClass;
import jquanta.music.Scale;

/// Reads a piece that is written in abc: music as plain text, where the letter C is the note C.
///
/// Many programs know abc, and [the standard](https://abcnotation.com/wiki/abc:standard:v2.1) is long. This reader knows a
/// small part of it, and the page docs/add_a_piece.md tells which part. If it finds anything else, it says so, with the number
/// of the line. It never skips a sign that changes the music. It also counts the beats of every bar.
public final class AbcReader {

    /// Lines that tell something about the piece and don't change its sound, such as its history. The reader skips them.
    private static final String FIELDS_TO_SKIP = "ABDFGHNORWXZw";
    private static final String FIELDS_TO_READ = "TCSMLQK";
    /// Directives start with %%. The standard has none for the year and the genre, so those two are ours. Other programs skip
    /// them. The third one says which voices are on one staff.
    private static final String YEAR = "%%year";
    private static final String GENRE = "%%genre";
    private static final String STAFFS = "%%score";

    private static final Pattern FIELD = Pattern.compile("([A-Za-z]):(.*)");
    private static final Pattern FRACTION = Pattern.compile("(\\d{1,2})/(\\d{1,2})");
    private static final Pattern TEMPO = Pattern.compile("(\\d{1,2})/(\\d{1,2})=(\\d{1,3})");
    private static final Pattern KEY = Pattern.compile("([A-G])([#b]?) ?(m|[Mm]in|[Mm]inor|[Mm]aj|[Mm]ajor)?");
    private static final Pattern VOICE = Pattern.compile("(\\S+)((?: +(?:clef=(?:treble|alto|tenor|bass)|name=\"[^\"]*\"))*)");
    private static final Pattern VOICE_NAME = Pattern.compile("name=\"([^\"]*)\"");
    private static final Pattern VOICE_CLEF = Pattern.compile("clef=(\\w+)");

    /// One thing in the music. The order matters: the longest sign comes first.
    private static final Pattern INLINE_VOICE = Pattern.compile("\\[V:([^\\]]*)\\]");
    private static final Pattern BAR_LINE = Pattern.compile("\\|\\]|\\[\\||\\|\\||\\|");
    private static final Pattern REPEAT = Pattern.compile("\\|?:|:\\||\\|?\\[?\\d");
    private static final String ONE_NOTE = "(?:\\^\\^|\\^|__|_|=)?[A-Ga-g][,']*";
    private static final Pattern NOTE = Pattern.compile("(\\^\\^|\\^|__|_|=)?([A-Ga-g])([,']*)");
    private static final Pattern SOUND = Pattern.compile(
            "(" + ONE_NOTE + "|\\[(?:" + ONE_NOTE + ")+\\]|z)(\\d*)(/*)(\\d*)(-?)");
    private static final Pattern SIGN = Pattern.compile("!([^!\\s]+)!");
    private static final Pattern REST_OF_BARS = Pattern.compile("Z(\\d*)");

    private final Map<String, String> header = new HashMap<>();
    private final Map<String, AbcVoice> voices = new LinkedHashMap<>();
    private AbcVoice voice;
    private Meter meter;
    private Scale key;
    private int unit;
    private int lineNumber;

    private AbcReader() {
    }

    /// Reads one piece.
    ///
    /// @param abc the text, with a line for each field such as `T:` for the title, and then the notes
    /// @throws IllegalArgumentException if something is missing, or wrong, or if this reader doesn't know it. The message tells
    ///                                  in which line
    public static Piece read(String abc) {
        return new AbcReader().piece(abc);
    }

    private Piece piece(String abc) {
        boolean over = false;
        for (String line : abc.lines().toList()) {
            lineNumber++;
            String text = line.strip();
            if (text.isEmpty()) {
                over |= key != null;
            } else if (text.startsWith("%%")) {
                directive(text);
            } else if (!text.startsWith("%")) {
                if (over) {
                    throw mistake("in abc, a piece ends at an empty line. Take that line away, or put this in another file.");
                }
                line(text.replaceAll("%.*", "").strip());
            }
        }
        if (key == null) {
            throw mistake("the line K: is missing. It gives the key, such as K:C, and the notes come after it.");
        }
        return finish();
    }

    private void directive(String text) {
        String[] parts = text.split("\\s+", 2);
        switch (parts[0]) {
            case YEAR, GENRE -> put(parts[0], parts.length < 2 ? "" : parts[1].strip());
            case STAFFS -> { }
            default -> throw unknown(parts[0]);
        }
    }

    private void line(String text) {
        Matcher field = FIELD.matcher(text);
        if (!field.matches()) {
            if (key == null) {
                throw mistake("the notes start after the line K:, which gives the key.");
            }
            music(text);
            return;
        }
        String name = field.group(1);
        String value = field.group(2).strip();
        if (name.equals("V")) {
            chooseVoice(value);
        } else if (key == null && FIELDS_TO_READ.contains(name)) {
            put(name + ":", value);
            switch (name) {
                case "M" -> meter = meter(value);
                case "L" -> unit = ticks(value);
                case "K" -> startTheNotes(value);
                default -> { }
            }
        } else if (FIELDS_TO_READ.contains(name)) {
            throw mistake(name + ": can't come after K:, so it can't change in the middle of a piece.");
        } else if (!FIELDS_TO_SKIP.contains(name)) {
            throw unknown(name + ":");
        }
    }

    private void put(String field, String value) {
        if (value.isEmpty()) {
            throw mistake("there is nothing behind " + field);
        }
        if (header.put(field, value) != null) {
            throw mistake(field + " is there twice.");
        }
    }

    private void startTheNotes(String value) {
        key = key(value);
        List<String> missing = new ArrayList<>(List.of("T:", "C:", "S:", "M:", "L:", "Q:"));
        missing.removeAll(header.keySet());
        if (!missing.isEmpty()) {
            throw mistake("before K:, this is missing: " + String.join(" ", missing));
        }
    }

    // The fields

    private Meter meter(String text) {
        String numbers = text.equals("C") ? "4/4" : text.equals("C|") ? "2/2" : text;
        Matcher fraction = FRACTION.matcher(numbers);
        if (!fraction.matches()) {
            throw mistake("write the meter as M:3/4.");
        }
        return checked(() -> new Meter(Integer.parseInt(fraction.group(1)), Integer.parseInt(fraction.group(2))));
    }

    /// How many ticks a part of a whole note lasts, such as 1/8.
    private int ticks(String text) {
        Matcher fraction = FRACTION.matcher(text);
        if (!fraction.matches() || fraction.group(2).matches("0+")) {
            throw mistake("write a length as 1/8.");
        }
        return ticks(AbcVoice.TICKS_PER_WHOLE_NOTE, Integer.parseInt(fraction.group(1)), Integer.parseInt(fraction.group(2)));
    }

    private int ticks(int ticks, int times, int part) {
        if (times < 1 || part < 1 || ticks * (long) times % part != 0 || ticks * (long) times / part > Integer.MAX_VALUE) {
            throw mistake("a note can't have the length " + times + "/" + part + " here.");
        }
        return Math.toIntExact(ticks * (long) times / part);
    }

    private Scale key(String text) {
        Matcher parts = KEY.matcher(text);
        if (!parts.matches()) {
            throw mistake("this reader knows the major and minor keys, such as K:G, K:Bb, K:F#m and K:C minor. It doesn't know "
                    + text + ".");
        }
        Accidental sign = parts.group(2).equals("#") ? Accidental.SHARP
                : parts.group(2).equals("b") ? Accidental.FLAT : Accidental.NATURAL;
        PitchClass tonic = new PitchClass(Letter.valueOf(parts.group(1)), sign);
        String kind = parts.group(3) == null ? "major" : parts.group(3).toLowerCase();
        return checked(() -> kind.startsWith("maj") ? Scale.major(tonic) : Scale.minor(tonic));
    }

    private void chooseVoice(String text) {
        Matcher parts = VOICE.matcher(text);
        if (!parts.matches()) {
            throw mistake("this reader knows voices such as V:1 and V:2 clef=bass name=\"Left hand\", but not V:" + text);
        }
        String id = parts.group(1);
        Matcher name = VOICE_NAME.matcher(parts.group(2));
        String fullName = name.find() ? name.group(1) : null;
        voice = voices.computeIfAbsent(id, AbcVoice::new);
        if (fullName != null) {
            voice.name = fullName;
        }
        // A name can be anything, also "clef=alto"
        Matcher clef = VOICE_CLEF.matcher(name.replaceAll(""));
        if (clef.find()) {
            voice.clef = clef.group(1);
        }
    }

    // The notes

    private void music(String text) {
        Matcher at = SOUND.matcher(text);
        int i = 0;
        while (i < text.length()) {
            at.region(i, text.length());
            if (Character.isWhitespace(text.charAt(i))) {
                i++;
                continue;
            }
            if (at.usePattern(INLINE_VOICE).lookingAt()) {
                chooseVoice(at.group(1).strip());
                i = at.end();
                continue;
            }
            if (voice == null) {
                chooseVoice("1");
            }
            if (at.usePattern(SIGN).lookingAt()) {
                sign(at.group(1));
                i = at.end();
            } else if (text.startsWith("(3", i) && !text.startsWith("(3:", i)) {
                check(voice::startTriplet);
                i += 2;
            } else if (at.usePattern(REPEAT).lookingAt()) {
                throw mistake("this reader doesn't know repeats. Write those bars again.");
            } else if (at.usePattern(BAR_LINE).lookingAt()) {
                check(() -> voice.endBar(meter));
                i = at.end();
            } else if (at.usePattern(REST_OF_BARS).lookingAt()) {
                int bars = at.group(1).isEmpty() ? 1 : Integer.parseInt(at.group(1));
                check(() -> voice.restBars(bars, meter));
                i = at.end();
            } else if (at.usePattern(SOUND).lookingAt()) {
                sound(at);
                i = at.end();
            } else {
                throw unknown(text.substring(i).split("\\s")[0]);
            }
        }
    }

    /// A sign between two exclamation marks counts for the note behind it. The long names mean the same as the short ones.
    private void sign(String name) {
        switch (name) {
            case "fermata" -> voice.held = true;
            case "<(", "crescendo(" -> voice.startToChange("<");
            case "<)", "crescendo)" -> voice.endToChange("<");
            case ">(", "diminuendo(" -> voice.startToChange(">");
            case ">)", "diminuendo)" -> voice.endToChange(">");
            default -> {
                if (!AbcVoice.isLoudness(name)) {
                    throw unknown("!" + name + "!");
                }
                check(() -> voice.loudness(name));
            }
        }
    }

    private void sound(Matcher at) {
        int times = at.group(2).isEmpty() ? 1 : Integer.parseInt(at.group(2));
        int slashes = at.group(3).length();
        if (!at.group(4).isEmpty() && slashes != 1) {
            throw unknown(at.group());
        }
        int part = at.group(4).isEmpty() ? 1 << slashes : Integer.parseInt(at.group(4));
        int length = ticks(unit, times, part);
        List<Note> notes = new ArrayList<>();
        if (!at.group(1).equals("z")) {
            Matcher note = NOTE.matcher(at.group(1));
            while (note.find()) {
                notes.add(note(note.group(1), note.group(2), note.group(3)));
            }
        }
        check(() -> voice.add(notes, length, !at.group(5).isEmpty()));
    }

    /// A capital C is the C in the middle of the piano, and a small c is one octave higher. Every ' adds an octave, and every
    /// comma takes one away.
    private Note note(String sign, String letterText, String octaves) {
        Letter letter = Letter.valueOf(letterText.toUpperCase());
        int octave = Character.isUpperCase(letterText.charAt(0)) ? 4 : 5;
        for (char c : octaves.toCharArray()) {
            octave += c == '\'' ? 1 : -1;
        }
        Accidental written = sign == null ? null : switch (sign) {
            case "^^" -> Accidental.DOUBLE_SHARP;
            case "^" -> Accidental.SHARP;
            case "_" -> Accidental.FLAT;
            case "__" -> Accidental.DOUBLE_FLAT;
            default -> Accidental.NATURAL;
        };
        Accidental inKey = key.notes().stream().filter(n -> n.letter() == letter).findFirst().orElseThrow().accidental();
        int finalOctave = octave;
        Note note = checked(() -> new Note(new PitchClass(letter, voice.accidental(letter, finalOctave, written, inKey)), finalOctave));
        if (note.midi() < 0 || note.midi() > 127) {
            throw mistake("the note " + note + " is too low or too high.");
        }
        return note;
    }

    // The end

    private Piece finish() {
        Matcher tempo = TEMPO.matcher(header.get("Q:"));
        if (!tempo.matches() || Integer.parseInt(tempo.group(3)) == 0) {
            throw mistake("write the tempo as Q:1/4=120. That is 120 quarter notes in a minute.");
        }
        double ticksPerMinute = ticks(tempo.group(1) + "/" + tempo.group(2)) * Double.parseDouble(tempo.group(3));
        if (voices.isEmpty()) {
            throw mistake("there are no notes.");
        }
        voices.values().forEach(v -> check(() -> v.end(meter)));
        AbcVoice first = voices.values().iterator().next();
        for (AbcVoice other : voices.values()) {
            if (other.position != first.position || other.upbeat != first.upbeat) {
                throw mistake("voice " + other.name + " has " + other.bars + " bars and " + other.beats(other.upbeat, meter)
                        + " beats before them. For voice " + first.name + ", that is " + first.bars + " and "
                        + first.beats(first.upbeat, meter) + ".");
            }
        }
        String year = header.get(YEAR);
        if (year == null || !year.matches("\\d{3,4}") || header.get(GENRE) == null) {
            throw mistake("the lines " + YEAR + " and " + GENRE + " are missing or wrong. Write them as " + YEAR + " 1722 and "
                    + GENRE + " classical.");
        }
        int ticksPerBeat = AbcVoice.TICKS_PER_WHOLE_NOTE / meter.beatNote();
        return new Piece(header.get("T:"), header.get("C:"), Integer.parseInt(year), header.get(GENRE), header.get("S:"),
                ticksPerMinute / ticksPerBeat, meter, key, first.upbeat / (double) ticksPerBeat,
                voices.values().stream().map(v -> v.toVoice(meter)).toList());
    }

    // What to say if something is wrong

    private IllegalArgumentException unknown(String what) {
        return mistake("this reader doesn't know " + what + ". The page Add a piece tells what you can use.");
    }

    private IllegalArgumentException mistake(String message) {
        return new IllegalArgumentException("Line " + lineNumber + ": " + message);
    }

    private void check(Runnable part) {
        checked(() -> {
            part.run();
            return null;
        });
    }

    /// Adds the number of the line to the message of any mistake.
    private <T> T checked(java.util.function.Supplier<T> part) {
        try {
            return part.get();
        } catch (IllegalArgumentException e) {
            throw mistake(e.getMessage());
        }
    }
}
