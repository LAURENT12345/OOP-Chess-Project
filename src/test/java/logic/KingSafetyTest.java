package logic;

import model.Move;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.TreeSet;

import static logic.TestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Không được đi nước làm Vua của mình bị chiếu. */
class KingSafetyTest {
    @Test
    void pinnedPieceCannotMove() {
        Game game = Game.fromFen("4r1k1/8/8/8/8/8/4B3/4K3 w - - 0 1");
        assertTrue(game.getLegalMoves(p("e2")).isEmpty());
        assertFalse(game.makeMove("e2d3"));
    }

    @Test
    void kingCannotStepOntoAttackedSquare() {
        Game game = Game.fromFen("7k/8/8/8/8/8/r7/4K3 w - - 0 1");

        Set<String> moves = new TreeSet<>();
        for (Move m : game.getLegalMoves(p("e1"))) {
            moves.add(m.toString());
        }
        assertEquals(Set.of("e1-d1", "e1-f1"), moves);
        assertFalse(game.makeMove("e1e2"));
    }

    @Test
    void kingCanCaptureUndefendedCheckingPiece() {
        Game game = Game.fromFen("4k3/8/8/8/8/8/4q3/4K3 w - - 0 1");
        assertEquals(GameStatus.CHECK, game.getStatus());
        assertTrue(game.makeMove("e1e2"));
    }

    @Test
    void kingCannotCaptureDefendedPiece() {
        Game game = Game.fromFen("4k3/8/8/8/8/8/3rq3/4K3 w - - 0 1");
        assertFalse(game.makeMove("e1e2")); // hậu e2 được xe d2 bảo vệ
    }

    @Test
    void mustAnswerCheck() {
        Game game = Game.fromFen("4r1k1/8/8/8/8/8/P7/4K3 w - - 0 1");
        assertEquals(GameStatus.CHECK, game.getStatus());
        assertFalse(game.makeMove("a2a3")); // không giải được chiếu
        assertTrue(game.makeMove("e1d1"));
    }

    @Test
    void enPassantCannotExposeKing() {
        // Bắt tốt qua đường sẽ làm lộ Vua trắng trước xe đen cùng hàng 5 → không hợp lệ.
        Game game = Game.fromFen("8/8/8/KPp4r/8/8/8/7k w - c6 0 1");
        assertFalse(game.makeMove("b5c6"));
    }
}
