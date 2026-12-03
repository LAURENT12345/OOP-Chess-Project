package logic;

import model.Move;
import model.Position;

/** Hàm dùng chung cho các test của engine. */
final class TestUtil {
    private TestUtil() {
    }

    static Position p(String algebraic) {
        return Position.fromAlgebraic(algebraic);
    }

    /** Đi liên tiếp các nước dạng "e2e4"; test hỏng nếu có nước không hợp lệ. */
    static void play(Game game, String... moves) {
        for (String m : moves) {
            if (!game.makeMove(m)) {
                throw new AssertionError("Nước đi không hợp lệ: " + m + " (thế cờ " + game.toFen() + ")");
            }
        }
    }

    /** Vua ở {@code from} có nước nhập thành tới {@code to} không. */
    static boolean canCastle(Game game, String from, String to) {
        for (Move m : game.getLegalMoves(p(from))) {
            if (m.isCastling() && m.getTo().equals(p(to))) {
                return true;
            }
        }
        return false;
    }
}
