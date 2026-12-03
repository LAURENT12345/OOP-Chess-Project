package logic;

import model.Color;
import org.junit.jupiter.api.Test;

import static logic.TestUtil.p;
import static logic.TestUtil.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Fool's mate: chiếu hết sau 4 nước. */
class FoolsMateTest {
    @Test
    void blackMatesInFourPlies() {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");

        assertEquals(GameStatus.CHECKMATE, game.getStatus());
        assertEquals(Color.BLACK, game.getWinner());
        assertEquals(Color.WHITE, game.getTurn());
        assertEquals(p("e1"), game.getCheckedKingPosition());
    }

    @Test
    void noMoveAllowedAfterCheckmate() {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");

        assertFalse(game.makeMove("a2a3"));
        assertEquals(true, game.getAllLegalMoves().isEmpty());
    }

    @Test
    void checkIsReportedBeforeMate() {
        Game game = new Game();
        play(game, "e2e4", "f7f6", "d1h5");
        assertEquals(GameStatus.CHECK, game.getStatus());
        assertEquals(p("e8"), game.getCheckedKingPosition());
    }
}
