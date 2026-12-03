package logic;

import model.Board;
import model.Color;
import model.Move;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Perft: đếm số thế cờ đạt được sau N nước. So với các số chuẩn đã biết để chứng minh
 * sinh nước đi (kể cả nhập thành, bắt tốt qua đường, phong cấp, ghim quân) là đúng.
 * Nguồn số liệu: https://www.chessprogramming.org/Perft_Results
 */
class PerftTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
    private static final String POSITION_3 = "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";
    private static final String POSITION_4 =
            "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1";
    private static final String POSITION_5 = "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8";
    private static final String POSITION_6 =
            "r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w - - 0 10";

    /** Perft chỉ dùng Board + Rules (bản copy mỗi nước). */
    private static long perft(Board board, Color side, int depth) {
        if (depth == 0) {
            return 1;
        }
        long nodes = 0;
        for (Move m : Rules.getAllLegalMoves(board, side)) {
            Board next = board.copy();
            next.applyMove(m);
            nodes += perft(next, side.opposite(), depth - 1);
        }
        return nodes;
    }

    private static void check(String fen, long... expected) {
        Game game = Game.fromFen(fen);
        for (int d = 0; d < expected.length; d++) {
            assertEquals(expected[d], perft(game.getBoard(), game.getTurn(), d + 1),
                    "perft depth " + (d + 1) + " của " + fen);
        }
    }

    @Test
    void startPosition() {
        check(START, 20, 400, 8902, 197281);
    }

    @Test
    void kiwipete_castlingEnPassantPins() {
        check(KIWIPETE, 48, 2039, 97862);
    }

    @Test
    void position3_enPassantPinsEndgame() {
        check(POSITION_3, 14, 191, 2812, 43238);
    }

    @Test
    void position4_promotionsAndCastlingChecks() {
        check(POSITION_4, 6, 264, 9467);
    }

    @Test
    void position5_promotionCaptureCheck() {
        check(POSITION_5, 44, 1486, 62379);
    }

    @Test
    void position6_middlegame() {
        check(POSITION_6, 46, 2079, 89890);
    }
}
