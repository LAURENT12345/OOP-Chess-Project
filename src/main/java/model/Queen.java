package model;

import java.util.ArrayList;
import java.util.List;

/** Quân Hậu: đi như Xe + Tượng. */
public class Queen extends Piece {
    public Queen(Color color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : Rook.DIRECTIONS) {
            addSlidingMoves(board, from, d[0], d[1], moves);
        }
        for (int[] d : Bishop.DIRECTIONS) {
            addSlidingMoves(board, from, d[0], d[1], moves);
        }
        return moves;
    }
}
