package model;

import java.util.ArrayList;
import java.util.List;

/** Quân Xe: đi thẳng theo hàng/cột. */
public class Rook extends Piece {
    static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public Rook(Color color) {
        super(color, PieceType.ROOK);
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
