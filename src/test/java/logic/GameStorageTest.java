package logic;

import model.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static logic.TestUtil.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStorageTest {
    @TempDir
    Path dir;

    @Test
    void roundTripKeepsPositionNamesClocksAndMeta() throws IOException {
        Game game = new Game(new model.Player("Nhân", Color.WHITE, 0), new model.Player("Trình", Color.BLACK, 0));
        new GameClock(game, 300_000).tick(12_000);
        play(game, "e2e4", "e7e5", "g1f3", "b8c6", "f1c4");

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("mode", "TWO_PLAYERS");
        Path file = dir.resolve("a.chess");
        GameStorage.save(game, meta, file);

        GameStorage.Loaded loaded = GameStorage.load(file);
        Game copy = loaded.getGame();
        assertEquals(game.toFen(), copy.toFen());
        assertEquals("Nhân", copy.getPlayer(Color.WHITE).getName());
        assertEquals("Trình", copy.getPlayer(Color.BLACK).getName());
        assertEquals(288_000, copy.getPlayer(Color.WHITE).getTimeLeftMillis());
        assertEquals(game.getHistory().toCoordinateString(), copy.getHistory().toCoordinateString());
        assertEquals("TWO_PLAYERS", loaded.getMeta().get("mode"));
        assertTrue(copy.canUndo()); // lịch sử đầy đủ nên Undo được
    }

    @Test
    void roundTripKeepsSpecialMoves() throws IOException {
        // Có bắt tốt qua đường và nhập thành: file lưu danh sách nước nên phải đi lại đúng.
        Game game = new Game();
        play(game, "e2e4", "a7a6", "e4e5", "d7d5", "e5d6", "g8f6", "g1f3", "b8c6", "f1e2", "e7e6", "e1g1");
        Path file = dir.resolve("b.chess");
        GameStorage.save(game, null, file);
        assertEquals(game.toFen(), GameStorage.load(file).getGame().toFen());
    }

    @Test
    void resignedGameStaysResigned() throws IOException {
        Game game = new Game();
        play(game, "e2e4");
        game.resign(Color.BLACK);
        Path file = dir.resolve("c.chess");
        GameStorage.save(game, null, file);

        Game copy = GameStorage.load(file).getGame();
        assertEquals(GameStatus.RESIGNED, copy.getStatus());
        assertEquals(Color.WHITE, copy.getWinner());
    }

    @Test
    void checkmatedGameIsRestoredFromMoves() throws IOException {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");
        Path file = dir.resolve("d.chess");
        GameStorage.save(game, null, file);
        assertEquals(GameStatus.CHECKMATE, GameStorage.load(file).getGame().getStatus());
    }

    @Test
    void rejectsFileWithoutHeader() throws IOException {
        Path file = dir.resolve("bad1.chess");
        Files.write(file, List.of("hello", "moves=e2e4"), StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> GameStorage.load(file));
    }

    @Test
    void rejectsIllegalMove() throws IOException {
        Path file = dir.resolve("bad2.chess");
        Files.write(file, List.of("OOP-CHESS-SAVE 1", "moves=e2e4 e2e4"), StandardCharsets.UTF_8);
        IOException e = assertThrows(IOException.class, () -> GameStorage.load(file));
        assertTrue(e.getMessage().contains("e2e4"));
    }

    @Test
    void rejectsBrokenNumbers() throws IOException {
        Path file = dir.resolve("bad3.chess");
        Files.write(file, List.of("OOP-CHESS-SAVE 1", "timeWhite=abc", "moves="), StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> GameStorage.load(file));
    }

    @Test
    void missingFileIsReportedAsIoException() {
        assertThrows(IOException.class, () -> GameStorage.load(dir.resolve("none.chess")));
    }
}
