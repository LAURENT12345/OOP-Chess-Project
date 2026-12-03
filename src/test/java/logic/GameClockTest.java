package logic;

import model.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameClockTest {
    @Test
    void onlyCurrentPlayerLosesTime() {
        Game game = new Game();
        GameClock clock = new GameClock(game, 60_000);
        clock.tick(5_000);
        assertEquals(55_000, game.getPlayer(Color.WHITE).getTimeLeftMillis());
        assertEquals(60_000, game.getPlayer(Color.BLACK).getTimeLeftMillis());
    }

    @Test
    void clockFollowsTheTurn() {
        Game game = new Game();
        GameClock clock = new GameClock(game, 60_000);
        clock.tick(3_000);
        game.makeMove("e2e4");
        clock.tick(7_000);
        assertEquals(57_000, game.getPlayer(Color.WHITE).getTimeLeftMillis());
        assertEquals(53_000, game.getPlayer(Color.BLACK).getTimeLeftMillis());
    }

    @Test
    void timeoutEndsGameWithLoser() {
        Game game = new Game();
        GameClock clock = new GameClock(game, 10_000);
        assertNull(clock.tick(9_000));
        assertEquals(Color.WHITE, clock.tick(2_000));
        assertEquals(GameStatus.TIMEOUT, game.getStatus());
        assertEquals(Color.BLACK, game.getWinner());
        assertEquals(0, game.getPlayer(Color.WHITE).getTimeLeftMillis());
    }

    @Test
    void stopsWhenGameIsOver() {
        Game game = new Game();
        GameClock clock = new GameClock(game, 60_000);
        game.resign(Color.WHITE);
        assertNull(clock.tick(30_000));
        assertEquals(60_000, game.getPlayer(Color.WHITE).getTimeLeftMillis());
    }

    @Test
    void unlimitedClockNeverRunsOut() {
        Game game = new Game();
        GameClock clock = new GameClock(game, 0);
        assertFalse(clock.isEnabled());
        assertNull(clock.tick(1_000_000));
        assertFalse(game.isOver());
        assertEquals("∞", clock.format(Color.WHITE));
    }

    @Test
    void formatsMinutesAndSeconds() {
        assertEquals("05:00", GameClock.format(300_000));
        assertEquals("00:01", GameClock.format(1));
        assertEquals("01:05", GameClock.format(65_000));
        assertEquals("00:00", GameClock.format(0));
    }
}
