package model;

import logic.Game;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveHistoryTest {
    @Test
    void displayLinesPairWhiteAndBlackMoves() {
        Game game = new Game();
        for (String m : List.of("e2e4", "e7e5", "g1f3")) {
            game.makeMove(m);
        }
        assertEquals(List.of("1. e2-e4   e7-e5", "2. g1-f3"), game.getHistory().toDisplayLines());
        assertEquals("e2e4 e7e5 g1f3", game.getHistory().toCoordinateString());
    }

    @Test
    void notationMarksCapturesCastlingAndPromotion() {
        Game game = Game.fromFen("r3k2r/P7/8/8/8/8/8/R3K2R w KQkq - 0 1");
        game.makeMove("e1g1");
        game.makeMove("a8a7"); // Xe đen ăn Tốt trắng a7
        List<Move> moves = game.getMoveHistory();
        assertEquals("O-O", moves.get(0).toString());
        assertEquals("a8xa7", moves.get(1).toString());
    }

    @Test
    void followsUndoAndRedo() {
        Game game = new Game();
        game.makeMove("e2e4");
        game.makeMove("e7e5");
        game.undo();
        assertEquals(1, game.getHistory().size());
        game.redo();
        assertEquals(2, game.getHistory().size());
        assertEquals("e7-e5", game.getHistory().getLast().toString());
    }

    @Test
    void blackFirstGameNumbersFromBlackMove() {
        Game game = Game.fromFen("4k3/8/8/8/8/8/8/4K3 b - - 0 1");
        game.makeMove("e8e7");
        game.makeMove("e1e2");
        assertEquals(List.of("1. ...   e8-e7", "2. e1-e2"), game.getHistory().toDisplayLines());
    }

    @Test
    void emptyHistory() {
        MoveHistory h = new MoveHistory();
        assertTrue(h.isEmpty());
        assertNull(h.getLast());
        assertNull(h.removeLast());
        assertTrue(h.toDisplayLines().isEmpty());
    }
}
