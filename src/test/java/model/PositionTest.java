package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionTest {
    @Test
    void algebraicConversion() {
        Position e2 = Position.fromAlgebraic("e2");
        assertEquals(6, e2.getRow());
        assertEquals(4, e2.getCol());
        assertEquals("e2", e2.toAlgebraic());
        assertEquals(new Position(0, 0), Position.fromAlgebraic("a8"));
        assertEquals("h1", new Position(7, 7).toAlgebraic());
    }

    @Test
    void invalidAlgebraicIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Position.fromAlgebraic("i1"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromAlgebraic("a9"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromAlgebraic("e"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromAlgebraic(null));
    }

    @Test
    void insideBoardCheck() {
        assertTrue(new Position(0, 7).isValid());
        assertFalse(new Position(-1, 0).isValid());
        assertFalse(new Position(3, 8).isValid());
        assertTrue(Position.isInside(7, 7));
        assertFalse(Position.isInside(8, 0));
    }

    @Test
    void equalsAndHashCode() {
        assertEquals(new Position(3, 4), new Position(3, 4));
        assertEquals(new Position(3, 4).hashCode(), new Position(3, 4).hashCode());
        assertNotEquals(new Position(3, 4), new Position(4, 3));
    }

    @Test
    void offset() {
        assertEquals(new Position(5, 4), new Position(6, 4).offset(-1, 0));
        assertFalse(new Position(0, 0).offset(-1, 0).isValid());
    }
}
