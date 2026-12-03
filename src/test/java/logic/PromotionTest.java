package logic;

import model.Move;
import model.PieceType;
import org.junit.jupiter.api.Test;

import static logic.TestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Phong cấp. */
class PromotionTest {
    private static final String PAWN_ON_A7 = "8/P6k/8/8/8/8/7K/8 w - - 0 1";

    @Test
    void offersFourPromotionChoices() {
        Game game = Game.fromFen(PAWN_ON_A7);
        assertTrue(game.isPromotionMove(p("a7"), p("a8")));
        long count = game.getLegalMoves(p("a7")).stream().filter(Move::isPromotion).count();
        assertEquals(4, count);
    }

    @Test
    void promotesToChosenPiece() {
        for (PieceType type : new PieceType[] {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT}) {
            Game game = Game.fromFen(PAWN_ON_A7);
            assertTrue(game.makeMove(p("a7"), p("a8"), type));
            assertEquals(type, game.getBoard().getPiece(p("a8")).getType());
        }
    }

    @Test
    void defaultsToQueen() {
        Game game = Game.fromFen(PAWN_ON_A7);
        assertTrue(game.makeMove(p("a7"), p("a8"), null));
        assertEquals(PieceType.QUEEN, game.getBoard().getPiece(p("a8")).getType());
        assertEquals("a7-a8=Q", game.getMoveHistory().get(0).toString());
    }

    @Test
    void undoRestoresPawn() {
        Game game = Game.fromFen(PAWN_ON_A7);
        game.makeMove(p("a7"), p("a8"), PieceType.KNIGHT);

        assertTrue(game.undo());

        assertEquals(PieceType.PAWN, game.getBoard().getPiece(p("a7")).getType());
        assertTrue(game.getBoard().isEmpty(p("a8")));
    }

    @Test
    void capturePromotion() {
        Game game = Game.fromFen("1n5k/P7/8/8/8/8/7K/8 w - - 0 1");
        assertTrue(game.makeMove("a7b8r"));
        assertEquals(PieceType.ROOK, game.getBoard().getPiece(p("b8")).getType());
        assertTrue(game.undo());
        assertEquals(PieceType.KNIGHT, game.getBoard().getPiece(p("b8")).getType());
    }

    @Test
    void blackPromotesOnRowOne() {
        Game game = Game.fromFen("8/8/8/8/8/k7/p7/7K b - - 0 1");
        assertTrue(game.makeMove("a2a1q"));
        assertEquals(PieceType.QUEEN, game.getBoard().getPiece(p("a1")).getType());
        assertEquals(model.Color.BLACK, game.getBoard().getPiece(p("a1")).getColor());
    }
}
