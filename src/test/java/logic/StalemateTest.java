package logic;

import model.Color;
import org.junit.jupiter.api.Test;

import static logic.TestUtil.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Stalemate: hết nước đi nhưng không bị chiếu thì hòa. */
class StalemateTest {
    @Test
    void stalematePositionIsDraw() {
        Game game = Game.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");

        assertEquals(GameStatus.STALEMATE, game.getStatus());
        assertNull(game.getWinner());
        assertEquals(Color.BLACK, game.getTurn());
        assertEquals(true, game.getAllLegalMoves().isEmpty());
    }

    @Test
    void stalemateReachedByAMove() {
        Game game = Game.fromFen("7k/8/5Q2/6K1/8/8/8/8 w - - 0 1");
        assertEquals(GameStatus.ONGOING, game.getStatus());

        play(game, "f6f7");

        assertEquals(GameStatus.STALEMATE, game.getStatus());
        assertEquals(true, game.isOver());
    }

    @Test
    void checkWithNoMovesIsMateNotStalemate() {
        Game game = Game.fromFen("7k/5Q2/6K1/8/8/8/8/8 w - - 0 1");
        play(game, "f7g7");
        assertEquals(GameStatus.CHECKMATE, game.getStatus());
        assertEquals(Color.WHITE, game.getWinner());
    }
}
