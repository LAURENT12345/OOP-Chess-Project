package logic;

import model.PieceType;
import org.junit.jupiter.api.Test;

import static logic.TestUtil.p;
import static logic.TestUtil.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Bắt tốt qua đường. */
class EnPassantTest {
    @Test
    void capturesPawnThatJustAdvancedTwoSquares() {
        Game game = new Game();
        play(game, "e2e4", "a7a6", "e4e5", "d7d5");

        assertTrue(game.makeMove("e5d6"));

        assertNull(game.getBoard().getPiece(p("d5")));
        assertNull(game.getBoard().getPiece(p("e5")));
        assertEquals(PieceType.PAWN, game.getBoard().getPiece(p("d6")).getType());
    }

    @Test
    void rightExpiresIfNotUsedImmediately() {
        Game game = new Game();
        play(game, "e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "h7h6");

        assertFalse(game.makeMove("e5d6"));
    }

    @Test
    void undoPutsBothPawnsBack() {
        Game game = new Game();
        play(game, "e2e4", "a7a6", "e4e5", "d7d5", "e5d6");

        assertTrue(game.undo());

        assertNotNull(game.getBoard().getPiece(p("d5")));
        assertNotNull(game.getBoard().getPiece(p("e5")));
        assertNull(game.getBoard().getPiece(p("d6")));
        assertTrue(game.makeMove("e5d6")); // vẫn bắt lại được sau Undo
    }

    @Test
    void notAvailableAfterSingleStep() {
        Game game = new Game();
        play(game, "e2e4", "d7d6", "e4e5", "d6d5");
        assertFalse(game.makeMove("e5d6")); // Tốt đen đi từng ô một, không bắt qua đường được
    }
}
