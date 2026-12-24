package jquanta.music.visuals;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TurnsTest {

    private final List<String> log = new ArrayList<>();
    private final Turns turns = new Turns();
    private final Turns.Piece first = piece("first");
    private final Turns.Piece second = piece("second");

    private Turns.Piece piece(String name) {
        return new Turns.Piece() {
            @Override
            public void open() {
                log.add("open " + name);
            }

            @Override
            public void stop() {
                log.add("stop " + name);
            }
        };
    }

    @Test
    public void testTheSecondWindowWaitsForTheMusicOfTheFirst() {
        turns.ask(first);
        turns.ask(second);
        assertEquals(List.of("open first"), log);
        turns.over(first);
        assertEquals(List.of("open first", "open second"), log);
    }

    @Test
    public void testPlayAgainStopsTheOther() {
        turns.ask(first);
        turns.over(first);
        turns.ask(second);
        turns.take(first);
        assertEquals(List.of("open first", "open second", "stop second"), log);
    }

    /** The first window is over already, so it doesn't end the turn of the second. */
    @Test
    public void testOnlyTheOneThatPlaysCanBeOver() {
        turns.ask(first);
        turns.over(first);
        turns.ask(second);
        turns.over(first);
        turns.ask(piece("third"));
        assertEquals(List.of("open first", "open second"), log);
    }
}
