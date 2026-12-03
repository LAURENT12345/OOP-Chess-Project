package model;

import java.util.ArrayList;
import java.util.List;

/** Quân Mã: nhảy hình chữ L, không bị cản. */
public class Knight extends Piece {
    static final int[][] OFFSETS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(Color color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] o : OFFSETS) {
            addStepMove(board, from, from.getRow() + o[0], from.getCol() + o[1], moves);
        }
        return moves;
    }
}
