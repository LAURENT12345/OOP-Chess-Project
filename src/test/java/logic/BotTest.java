package logic;

import model.Move;
import model.PieceType;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BotTest {
    @Test
    void randomBotAlwaysPlaysALegalMove() {
        BotStrategy bot = new RandomBot(new Random(1));
        Game game = new Game();
        for (int i = 0; i < 40 && !game.isOver(); i++) {
            Move m = bot.chooseMove(game);
            assertNotNull(m);
            assertTrue(game.makeMove(m), "Bot đi nước không hợp lệ: " + m);
        }
    }

    @Test
    void greedyBotCapturesWhenItCan() {
        // Chỉ có một nước ăn quân: Xe a1 ăn Tốt a5.
        Game game = Game.fromFen("7k/8/8/p7/8/8/8/R3K3 w - - 0 1");
        Move m = new GreedyBot(new Random(1)).chooseMove(game);
        assertEquals("a1xa5", m.toString());
    }

    @Test
    void greedyBotPrefersQueenOverPawn() {
        // Xe trắng ở d4: ăn được Tốt d7 (1) hoặc Hậu h4 (9).
        Game game = Game.fromFen("k7/3p4/8/8/3R3q/8/8/K7 w - - 0 1");
        Move m = new GreedyBot(new Random(5)).chooseMove(game);
        assertEquals("d4xh4", m.toString());
        assertEquals(PieceType.QUEEN, m.getCaptured().getType());
    }

    @Test
    void greedyBotPromotesToQueenWhenNothingToCapture() {
        Game game = Game.fromFen("8/P6k/8/8/8/8/7K/8 w - - 0 1");
        Move m = new GreedyBot(new Random(3)).chooseMove(game);
        assertEquals(PieceType.QUEEN, m.getPromotion());
    }

    @Test
    void botReturnsNullWhenNoMoves() {
        Game game = Game.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");
        assertNull(new RandomBot().chooseMove(game));
        assertNull(new GreedyBot().chooseMove(game));
    }

    @Test
    void greedyBotIsDeterministicWithSameSeed() {
        Game game = new Game();
        Move a = new GreedyBot(new Random(7)).chooseMove(game);
        Move b = new GreedyBot(new Random(7)).chooseMove(game);
        assertEquals(a, b);
    }
}
