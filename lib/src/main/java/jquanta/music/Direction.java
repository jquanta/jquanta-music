package jquanta.music;

/// Which way the voices may go from one chord to the next. A voice can always keep its note.
public enum Direction {

    /// Up or down, whatever is closest.
    ANY(9),
    /// No voice goes down.
    UP(12),
    /// No voice goes up.
    DOWN(12);

    private final int farthest;

    Direction(int farthest) {
        this.farthest = farthest;
    }

    /// A voice can move this many semitones when [VoiceLeading#smoothest] looks for the best notes. In one direction, it needs
    /// more room, because the closest note can be on the other side.
    int farthest() {
        return farthest;
    }

    /// Is a move of so many semitones in this direction? The number is less than 0 for a move down.
    boolean allows(int semitones) {
        return switch (this) {
            case ANY -> true;
            case UP -> semitones >= 0;
            case DOWN -> semitones <= 0;
        };
    }
}
