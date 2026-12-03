package logic;

import model.Color;
import model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm tra Command pattern: sau mọi nước đi + Undo, thế cờ (kể cả quyền nhập thành, ô bắt tốt
 * qua đường, lượt đi) phải trở về y hệt; Redo phải đưa về đúng thế sau nước đi.
 */
class CommandUndoTest {
    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
    private static final String PROMOTIONS =
            "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1";

    /** Đi thử mọi nước tới độ sâu {@code depth}, mỗi lần đi xong Undo rồi kiểm tra FEN không đổi. */
    private static long walk(Game game, int depth) {
        if (depth == 0) {
            return 1;
        }
        String before = game.toFen();
        long nodes = 0;
        for (Move m : game.getAllLegalMoves()) {
            assertTrue(game.makeMove(m));
            String after = game.toFen();
            nodes += walk(game, depth - 1);

            assertTrue(game.undo());
            assertEquals(before, game.toFen(), "Undo " + m + " không khôi phục đúng thế cờ");

            assertTrue(game.redo());
            assertEquals(after, game.toFen(), "Redo " + m + " không đưa về đúng thế cờ");
            assertTrue(game.undo());
        }
        return nodes;
    }

    @Test
    void undoRestoresPositionAfterEveryMove_startPosition() {
        assertEquals(8902, walk(new Game(), 3));
    }

    @Test
    void undoRestoresPositionAfterEveryMove_castlingAndEnPassant() {
        assertEquals(2039, walk(Game.fromFen(KIWIPETE), 2));
    }

    @Test
    void undoRestoresPositionAfterEveryMove_promotions() {
        assertEquals(264, walk(Game.fromFen(PROMOTIONS), 2));
    }

    @Test
    void newMoveClearsRedoStack() {
        Game game = new Game();
        assertTrue(game.makeMove("e2e4"));
        assertTrue(game.undo());
        assertTrue(game.canRedo());
        assertTrue(game.makeMove("d2d4"));
        assertFalse(game.canRedo());
    }

    @Test
    void moveHistoryFollowsUndoRedo() {
        Game game = new Game();
        game.makeMove("e2e4");
        game.makeMove("e7e5");
        assertEquals(2, game.getMoveHistory().size());
        game.undo();
        assertEquals(1, game.getMoveHistory().size());
        assertEquals(Color.BLACK, game.getTurn());
        game.redo();
        assertEquals("e7-e5", game.getLastMove().toString());
    }

    @Test
    void undoAfterCheckmateReopensTheGame() {
        Game game = new Game();
        for (String m : List.of("f2f3", "e7e5", "g2g4", "d8h4")) {
            assertTrue(game.makeMove(m));
        }
        assertEquals(GameStatus.CHECKMATE, game.getStatus());
        assertTrue(game.undo());
        assertEquals(GameStatus.ONGOING, game.getStatus());
        assertEquals(Color.BLACK, game.getTurn());
    }
}
