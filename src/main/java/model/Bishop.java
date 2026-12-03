package model;

import java.util.ArrayList;
import java.util.List;

/** Quân Tượng: đi chéo. */
public class Bishop extends Piece {
    static final int[][] DIRECTIONS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    public Bishop(Color color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : DIRECTIONS) {
            addSlidingMoves(board, from, d[0], d[1], moves);
        }
        return moves;
    }
}
