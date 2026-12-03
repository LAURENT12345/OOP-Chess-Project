package controller;

import logic.GameStatus;
import model.Color;
import model.PieceType;
import model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm thử luồng click của controller bằng một UiBridge giả (không cần JavaFX). */
class GameControllerTest {
    /** UiBridge giả: ghi lại thông báo, trả lời popup theo cấu hình, chạy việc đã hẹn khi được gọi. */
    static class FakeUi implements UiBridge {
        int refreshes;
        final List<String> announcements = new ArrayList<>();
        PieceType promotionChoice = PieceType.QUEEN;
        boolean drawAnswer = true;
        final List<Runnable> scheduled = new ArrayList<>();

        @Override
        public void refresh() {
            refreshes++;
        }

        @Override
        public void askPromotion(Color color, Consumer<PieceType> callback) {
            callback.accept(promotionChoice);
        }

        @Override
        public void askDrawResponse(Color responder, Consumer<Boolean> callback) {
            callback.accept(drawAnswer);
        }

        @Override
        public void announce(Announcement kind, String title, String message) {
            announcements.add(kind + ":" + title);
        }

        @Override
        public void schedule(long delayMillis, Runnable task) {
            scheduled.add(task);
        }

        void runScheduled() {
            List<Runnable> tasks = new ArrayList<>(scheduled);
            scheduled.clear();
            tasks.forEach(Runnable::run);
        }
    }

    private GameSettings settings;
    private FakeUi ui;
    private GameController controller;

    @BeforeEach
    void setUp() {
        settings = new GameSettings();
        ui = new FakeUi();
    }

    private void start() {
        controller = new GameController(settings, new Random(1));
        controller.setUi(ui);
        controller.newGame();
    }

    private void click(String... squares) {
        for (String s : squares) {
            controller.onSquareClicked(Position.fromAlgebraic(s));
        }
    }

    @Test
    void clickSelectsPieceAndShowsLegalMoves() {
        start();
        click("e2");
        assertEquals(Position.fromAlgebraic("e2"), controller.getSelected());
        assertEquals(2, controller.getSelectedMoves().size()); // e3, e4
    }

    @Test
    void clickingTargetSquareMovesThePiece() {
        start();
        click("e2", "e4");
        assertEquals(1, controller.getGame().getHistory().size());
        assertNull(controller.getSelected());
        assertEquals(Color.BLACK, controller.getGame().getTurn());
    }

    @Test
    void clickingOpponentPieceOrEmptySquareDoesNotSelect() {
        start();
        click("e7"); // quân đen khi đang lượt Trắng
        assertNull(controller.getSelected());
        click("e2", "e5"); // ô không hợp lệ → bỏ chọn
        assertNull(controller.getSelected());
        assertEquals(0, controller.getGame().getHistory().size());
    }

    @Test
    void clickingAnotherOwnPieceChangesSelection() {
        start();
        click("e2", "d2");
        assertEquals(Position.fromAlgebraic("d2"), controller.getSelected());
    }

    @Test
    void clickingSelectedPieceAgainDeselects() {
        start();
        click("e2", "e2");
        assertNull(controller.getSelected());
    }

    @Test
    void checkAnnouncementAndCheckmateAnnouncement() {
        start();
        click("e2", "e4", "f7", "f6", "d1", "h5");
        assertEquals(List.of("CHECK:Chiếu!"), ui.announcements);
        assertEquals(GameStatus.CHECK, controller.getGame().getStatus());

        start();
        ui.announcements.clear();
        click("f2", "f3", "e7", "e5", "g2", "g4", "d8", "h4");
        assertEquals(GameStatus.CHECKMATE, controller.getGame().getStatus());
        assertEquals(List.of("GAME_OVER:Chiếu hết!"), ui.announcements);
        assertTrue(controller.getStatusText().contains("thắng"));
        click("a2", "a3"); // ván đã kết thúc: bỏ qua click
        assertEquals(4, controller.getGame().getHistory().size());
    }

    @Test
    void promotionAsksUiAndAppliesChoice() {
        start();
        ui.promotionChoice = PieceType.KNIGHT;
        // Đi nhanh tới một Tốt phong cấp: a4 b5 axb5 a6 bxa6 Bb7 axb7 Nf6 bxa8
        click("a2", "a4", "b7", "b5", "a4", "b5", "a7", "a6", "b5", "a6", "c8", "b7", "a6", "b7", "g8", "f6");
        click("b7", "a8");
        assertEquals(PieceType.KNIGHT, controller.getGame().getBoard().getPiece(Position.fromAlgebraic("a8")).getType());
    }

    @Test
    void cancellingPromotionKeepsPawnInPlace() {
        start();
        ui.promotionChoice = null;
        click("a2", "a4", "b7", "b5", "a4", "b5", "a7", "a6", "b5", "a6", "c8", "b7", "a6", "b7", "g8", "f6");
        int before = controller.getGame().getHistory().size();
        click("b7", "a8");
        assertEquals(before, controller.getGame().getHistory().size());
        click("b7", "a8"); // hủy lần nữa: không bị kẹt chờ popup
        assertEquals(before, controller.getGame().getHistory().size());
    }

    @Test
    void resignEndsGameAndStatusNamesWinner() {
        settings.setWhiteName("Nhân");
        settings.setBlackName("Trình");
        start();
        click("e2", "e4");
        controller.resign(); // lượt Đen → Trình đầu hàng
        assertEquals(GameStatus.RESIGNED, controller.getGame().getStatus());
        assertEquals(Color.WHITE, controller.getGame().getWinner());
        assertTrue(controller.getStatusText().contains("Nhân"));
        assertEquals(List.of("GAME_OVER:Đầu hàng"), ui.announcements);
    }

    @Test
    void drawOfferAcceptedAndRejected() {
        start();
        ui.drawAnswer = false;
        controller.offerDraw();
        assertFalse(controller.getGame().isOver());
        assertEquals(List.of("INFO:Đề nghị hòa"), ui.announcements);

        ui.drawAnswer = true;
        controller.offerDraw();
        assertEquals(GameStatus.DRAW, controller.getGame().getStatus());
    }

    @Test
    void undoRedoThroughController() {
        start();
        click("e2", "e4", "e7", "e5");
        assertTrue(controller.canUndo());
        controller.undo();
        assertEquals(1, controller.getGame().getHistory().size());
        assertTrue(controller.canRedo());
        controller.redo();
        assertEquals(2, controller.getGame().getHistory().size());
    }

    @Test
    void newGameResetsEverything() {
        start();
        click("e2", "e4");
        controller.newGame();
        assertEquals(0, controller.getGame().getHistory().size());
        assertEquals(Color.WHITE, controller.getGame().getTurn());
    }

    @Test
    void clockRunsAndFlagsTimeout() {
        settings.setTimeMillis(10_000);
        start();
        assertFalse(controller.tick(4_000));
        assertEquals("00:06", controller.getClock().format(Color.WHITE));
        assertTrue(controller.tick(7_000));
        assertEquals(GameStatus.TIMEOUT, controller.getGame().getStatus());
        assertEquals(Color.BLACK, controller.getGame().getWinner());
        assertEquals(List.of("GAME_OVER:Hết giờ"), ui.announcements);
    }

    @Test
    void clockDoesNotRunWhileGameIsOver() {
        settings.setTimeMillis(10_000);
        start();
        controller.resign();
        controller.tick(5_000);
        assertEquals("00:10", controller.getClock().format(Color.WHITE));
    }

    @Test
    void botPlaysAfterHumanMoveWhenScheduled() {
        settings.setMode(GameMode.VS_RANDOM_BOT);
        start();
        click("e2", "e4");
        assertEquals(1, controller.getGame().getHistory().size());
        click("d2", "d4"); // máy đang nghĩ: bỏ qua click
        assertEquals(1, controller.getGame().getHistory().size());

        ui.runScheduled();
        assertEquals(2, controller.getGame().getHistory().size());
        assertEquals(Color.WHITE, controller.getGame().getTurn());
    }

    @Test
    void botMovesFirstWhenHumanPlaysBlack() {
        settings.setMode(GameMode.VS_GREEDY_BOT);
        settings.setHumanColor(Color.BLACK);
        start();
        assertTrue(controller.isFlipped());
        assertFalse(controller.isHumanTurn());
        ui.runScheduled();
        assertEquals(1, controller.getGame().getHistory().size());
        assertTrue(controller.isHumanTurn());
    }

    @Test
    void undoAgainstBotRewindsToHumanTurn() {
        settings.setMode(GameMode.VS_RANDOM_BOT);
        start();
        click("e2", "e4");
        ui.runScheduled();
        assertEquals(2, controller.getGame().getHistory().size());
        controller.undo();
        assertEquals(0, controller.getGame().getHistory().size());
        assertEquals(Color.WHITE, controller.getGame().getTurn());
    }

    @Test
    void botAcceptsDrawWhenMaterialIsEqual() {
        settings.setMode(GameMode.VS_RANDOM_BOT);
        start();
        // Quân hai bên còn bằng nhau → bot chấp nhận hòa.
        click("e2", "e4");
        ui.runScheduled();
        controller.offerDraw(); // cân bằng quân → bot chấp nhận
        assertEquals(GameStatus.DRAW, controller.getGame().getStatus());
    }

    @Test
    void saveAndLoadRestoresGameAndMode(@TempDir Path dir) throws IOException {
        settings.setWhiteName("Nhân");
        settings.setTimeMillis(60_000);
        start();
        click("e2", "e4", "e7", "e5");
        controller.tick(5_000);
        Path file = dir.resolve("g.chess");
        controller.save(file);

        GameSettings other = new GameSettings();
        GameController loaded = new GameController(other, new Random(1));
        FakeUi ui2 = new FakeUi();
        loaded.setUi(ui2);
        loaded.load(file);

        assertEquals(controller.getGame().toFen(), loaded.getGame().toFen());
        assertEquals("Nhân", loaded.getPlayerName(Color.WHITE));
        assertEquals("00:55", loaded.getClock().format(Color.WHITE));
        assertEquals(GameMode.TWO_PLAYERS, other.getMode());
        assertNotNull(loaded.getGame().getLastMove());
    }

    @Test
    void loadingBrokenFileKeepsCurrentGame(@TempDir Path dir) throws IOException {
        start();
        click("e2", "e4");
        Path file = dir.resolve("broken.chess");
        java.nio.file.Files.writeString(file, "khong phai file van co");
        try {
            controller.load(file);
        } catch (IOException expected) {
            // đúng như mong đợi
        }
        assertEquals(1, controller.getGame().getHistory().size());
    }

    @Test
    void staleScheduledBotMoveIsIgnoredAfterNewGame() {
        settings.setMode(GameMode.VS_RANDOM_BOT);
        start();
        click("e2", "e4");
        controller.stop(); // giả lập giao diện chuyển sang ván khác
        int before = controller.getGame().getHistory().size();
        ui.runScheduled();
        assertEquals(before, controller.getGame().getHistory().size());
    }
}
