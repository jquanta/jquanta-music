package jquanta.music.visuals;

import java.util.ArrayDeque;
import java.util.Queue;

/// Windows play one after the other, so that you never hear two pieces of music at the same time.
final class Turns {

    /// Something that opens and plays when it is its turn.
    interface Piece {

        void open();

        void stop();
    }

    private final Queue<Piece> waiting = new ArrayDeque<>();
    private Piece current;

    /// Opens the piece now, or when the music that plays now is over.
    void ask(Piece piece) {
        if (current == null) {
            current = piece;
            piece.open();
        } else {
            waiting.add(piece);
        }
    }

    /// Somebody wants to hear this piece now, so the other one stops.
    void take(Piece piece) {
        if (current != null && current != piece) {
            current.stop();
        }
        current = piece;
    }

    /// The music of this piece is over, so the next one opens.
    void over(Piece piece) {
        if (current == piece) {
            current = null;
            if (!waiting.isEmpty()) {
                ask(waiting.remove());
            }
        }
    }
}
