package jquanta.music;

import java.util.ArrayList;
import java.util.List;

/// A way to play a chord one note at a time, instead of all notes together. Musicians also call it a broken chord. The word
/// comes from *arpa*, which is Italian for a harp.
public enum Arpeggio {

    /// From low to high, such as A C E A.
    UP(false),
    /// From high to low, such as A E C A.
    DOWN(false),
    /// To the highest note and back, such as A C E A E C A.
    UP_AND_DOWN(true),
    /// To the lowest note and back.
    DOWN_AND_UP(true);

    private final boolean comesBack;

    Arpeggio(boolean comesBack) {
        this.comesBack = comesBack;
    }

    /// Does it end where it began? The note at the turn sounds only once.
    public boolean comesBack() {
        return comesBack;
    }

    /// The notes in the order in which they sound.
    ///
    /// @param notes the notes from low to high
    public List<Note> order(List<Note> notes) {
        List<Note> order = new ArrayList<>(this == UP || this == UP_AND_DOWN ? notes : notes.reversed());
        if (comesBack && !notes.isEmpty()) {
            order.addAll(List.copyOf(order).reversed().subList(1, notes.size()));
        }
        return List.copyOf(order);
    }
}
