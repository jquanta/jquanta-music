package jquanta.music.pieces;

/// A place where a voice gets louder or softer, at once or little by little.
///
/// @param start when it starts to change, in beats from the start of the piece
/// @param beats how long it takes, in beats. If this is 0, it changes at once
/// @param to    how loud it is after that, in the letters of musicians: "pp" (very soft), "p", "mp", "mf", "f" or "ff" (very
///              loud)
public record LoudnessChange(double start, double beats, String to) {
}
