package logic;

import model.PieceType;
import org.junit.jupiter.api.Test;

import static logic.TestUtil.canCastle;
import static logic.TestUtil.p;
import static logic.TestUtil.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Nhập thành: được khi đủ điều kiện, và bị chặn trong các trường hợp luật cấm. */
class CastlingTest {
    private static final String BOTH_SIDES = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";

    @Test
    void bothSidesAvailableAndRookMoves() {
        Game game = Game.fromFen(BOTH_SIDES);
        assertTrue(canCastle(game, "e1", "g1"));
        assertTrue(canCastle(game, "e1", "c1"));

        play(game, "e1g1");
        assertEquals(PieceType.KING, game.getBoard().getPiece(p("g1")).getType());
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(p("f1")).getType());
        assertNull(game.getBoard().getPiece(p("h1")));
        assertNull(game.getBoard().getPiece(p("e1")));
    }

    @Test
    void queenSideMovesRookToD1() {
        Game game = Game.fromFen(BOTH_SIDES);
        play(game, "e1c1");
        assertEquals(PieceType.KING, game.getBoard().getPiece(p("c1")).getType());
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(p("d1")).getType());
        assertNull(game.getBoard().getPiece(p("a1")));
    }

    @Test
    void blockedByPieceBetweenKingAndRook() {
        Game game = Game.fromFen("4k3/8/8/8/8/8/8/R3KB1R w KQ - 0 1");
        assertFalse(canCastle(game, "e1", "g1"));
        assertTrue(canCastle(game, "e1", "c1"));
    }

    @Test
    void blockedWhileInCheck() {
        Game game = Game.fromFen("4r1k1/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        assertEquals(GameStatus.CHECK, game.getStatus());
        assertFalse(canCastle(game, "e1", "g1"));
        assertFalse(canCastle(game, "e1", "c1"));
    }

    @Test
    void blockedWhenKingPassesThroughAttackedSquare() {
        Game game = Game.fromFen("5r1k/8/8/8/8/8/8/R3K2R w KQ - 0 1"); // xe f8 canh f1
        assertFalse(canCastle(game, "e1", "g1"));
        assertTrue(canCastle(game, "e1", "c1"));
    }

    @Test
    void blockedWhenKingLandsOnAttackedSquare() {
        Game game = Game.fromFen("6rk/8/8/8/8/8/8/R3K2R w KQ - 0 1"); // xe g8 canh g1
        assertFalse(canCastle(game, "e1", "g1"));
        assertTrue(canCastle(game, "e1", "c1"));
    }

    @Test
    void rookMayPassThroughAttackedSquare() {
        // Xe đen ở b8 canh b1: chỉ Xe đi qua b1, Vua không → vẫn nhập thành cánh Hậu được.
        Game game = Game.fromFen("1r5k/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        assertTrue(canCastle(game, "e1", "c1"));
    }

    @Test
    void blockedAfterKingHasMoved() {
        Game game = Game.fromFen(BOTH_SIDES);
        play(game, "e1e2", "a8a7", "e2e1", "a7a8");
        assertFalse(canCastle(game, "e1", "g1"));
        assertFalse(canCastle(game, "e1", "c1"));
    }

    @Test
    void blockedAfterRookHasMoved() {
        Game game = Game.fromFen(BOTH_SIDES);
        play(game, "h1g1", "a8a7", "g1h1", "a7a8");
        assertFalse(canCastle(game, "e1", "g1"));
        assertTrue(canCastle(game, "e1", "c1"));
    }

    @Test
    void undoRestoresCastlingRights() {
        Game game = Game.fromFen(BOTH_SIDES);
        play(game, "e1g1");
        assertTrue(game.undo());
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(p("h1")).getType());
        assertTrue(canCastle(game, "e1", "g1"));
    }
}
