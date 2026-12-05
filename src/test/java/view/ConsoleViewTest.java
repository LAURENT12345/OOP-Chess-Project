package view;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chơi thử giao diện dòng lệnh bằng đầu vào giả (không cần JavaFX). */
class ConsoleViewTest {
    /** Chạy một "phiên chơi" với các dòng nhập cho trước và trả về toàn bộ chữ in ra. */
    private static String play(String... lines) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(String.join("\n", lines) + "\n"));
        new ConsoleView(in, out).run();
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void foolsMateIsPlayableFromTheKeyboard() throws IOException {
        String screen = play("1", "", "f2f3", "e7 e5", "g2-g4", "d8h4", "quit");
        assertTrue(screen.contains("Chiếu hết!"), screen);
        assertTrue(screen.contains("Đen thắng"), screen);
    }

    @Test
    void showsBoardWithChessSymbolsByDefault() throws IOException {
        String screen = play("1", "", "quit");
        // Nền tối: quân Đen là ký tự rỗng (hàng 8), quân Trắng là ký tự đặc (hàng 1).
        assertTrue(screen.contains(" 8  \u2656 \u2658 \u2657 \u2655 \u2654 \u2657 \u2658 \u2656  8"), screen);
        assertTrue(screen.contains(" 1  \u265C \u265E \u265D \u265B \u265A \u265D \u265E \u265C  1"), screen);
        assertTrue(screen.contains("a b c d e f g h"), screen);
    }

    @Test
    void viewCommandCyclesThroughStylesUpToLetters() throws IOException {
        String light = play("1", "", "view", "quit");
        assertTrue(light.contains(" 1  \u2656 \u2658 \u2657 \u2655 \u2654 \u2657 \u2658 \u2656  1"), light);

        String letters = play("1", "", "view", "view", "quit");
        assertTrue(letters.contains(" 8  r n b q k b n r  8"), letters);
        assertTrue(letters.contains(" 1  R N B Q K B N R  1"), letters);
    }

    @Test
    void illegalAndUnknownInputIsExplainedAndGameContinues() throws IOException {
        String screen = play("1", "", "e2e5", "e7e5", "blah", "e2e4", "quit");
        assertTrue(screen.contains("không hợp lệ"), screen);
        assertTrue(screen.contains("không phải của Trắng") || screen.contains("không phải của"), screen);
        assertTrue(screen.contains("Không hiểu lệnh"), screen);
        assertTrue(screen.contains("e2-e4"), screen);
    }

    @Test
    void listsLegalMovesOfASquare() throws IOException {
        String screen = play("1", "", "g1", "quit");
        assertTrue(screen.contains("Nước đi hợp lệ của g1: f3 h3"), screen);
    }

    @Test
    void undoRedoAndHistory() throws IOException {
        String screen = play("1", "", "e2e4", "e7e5", "undo", "history", "redo", "history", "quit");
        assertTrue(screen.contains("1. e2-e4\n"), screen);
        assertTrue(screen.contains("1. e2-e4   e7-e5"), screen);
    }

    /** Các dòng nhập đưa Tốt trắng lên b7, sẵn sàng ăn Xe a8 và phong cấp. */
    private static java.util.List<String> promotionSetup() {
        java.util.List<String> lines = new java.util.ArrayList<>(java.util.List.of("1", ""));
        lines.addAll(java.util.List.of("a2a4", "b7b5", "a4b5", "a7a6", "b5a6", "c8b7", "a6b7", "g8f6"));
        return lines;
    }

    @Test
    void promotionPromptAsksForThePiece() throws IOException {
        java.util.List<String> lines = promotionSetup();
        lines.addAll(java.util.List.of("b7a8", "n", "quit"));
        String screen = play(lines.toArray(new String[0]));
        assertTrue(screen.contains("Phong cấp thành"), screen);
        assertTrue(screen.contains("b7xa8=N"), screen);
    }

    @Test
    void typedPromotionLetterSkipsThePrompt() throws IOException {
        java.util.List<String> lines = promotionSetup();
        lines.addAll(java.util.List.of("b7a8r", "quit"));
        String screen = play(lines.toArray(new String[0]));
        assertFalse(screen.contains("Phong cấp thành"), screen);
        assertTrue(screen.contains("b7xa8=R"), screen);
    }

    @Test
    void resignEndsTheGame() throws IOException {
        String screen = play("1", "", "e2e4", "resign", "e7e5", "quit");
        assertTrue(screen.contains("đã đầu hàng"), screen);
        assertTrue(screen.contains("Ván đã kết thúc"), screen);
    }

    @Test
    void botRepliesImmediately() throws IOException {
        String screen = play("2", "w", "0", "e2e4", "history", "quit");
        // Sau nước của người, máy đã đi: lịch sử có một dòng với cả hai nước.
        assertTrue(screen.matches("(?s).*1\\. e2-e4   \\S+.*"), screen);
    }

    @Test
    void drawRequiresTheOtherPlayersAnswer() throws IOException {
        String declined = play("1", "", "e2e4", "draw", "n", "quit");
        assertTrue(declined.contains("bị từ chối"), declined);
        String accepted = play("1", "", "e2e4", "draw", "y", "quit");
        assertTrue(accepted.contains("Hòa!"), accepted);
    }

    @Test
    void endOfInputExitsCleanly() throws IOException {
        play("1", "");
    }
}
