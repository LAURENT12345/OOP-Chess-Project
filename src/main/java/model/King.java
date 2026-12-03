package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Quân Vua: đi 1 ô mọi hướng và nhập thành.
 * <p>
 * Ở đây chỉ kiểm tra điều kiện "hình thức" của nhập thành (Vua + Xe chưa đi, ô giữa trống).
 * Điều kiện Vua không bị chiếu / không đi qua ô bị chiếu do {@code logic.Rules} kiểm tra.
 */
public class King extends Piece {
    static final int[][] OFFSETS = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] o : OFFSETS) {
            addStepMove(board, from, from.getRow() + o[0], from.getCol() + o[1], moves);
        }
        addCastlingMoves(board, from, moves);
        return moves;
    }

    private void addCastlingMoves(Board board, Position from, List<Move> moves) {
        int homeRow = color == Color.WHITE ? 7 : 0;
        if (hasMoved() || from.getRow() != homeRow || from.getCol() != 4) {
            return;
        }
        // Nhập thành cánh Vua (gần): Xe ở cột h, ô f và g trống.
        if (hasUnmovedRook(board, homeRow, 7)
                && board.isEmpty(homeRow, 5) && board.isEmpty(homeRow, 6)) {
            moves.add(Move.castling(from, new Position(homeRow, 6), this));
        }
        // Nhập thành cánh Hậu (xa): Xe ở cột a, ô b, c, d trống.
        if (hasUnmovedRook(board, homeRow, 0)
                && board.isEmpty(homeRow, 1) && board.isEmpty(homeRow, 2) && board.isEmpty(homeRow, 3)) {
            moves.add(Move.castling(from, new Position(homeRow, 2), this));
        }
    }

    private boolean hasUnmovedRook(Board board, int row, int col) {
        Piece p = board.getPiece(row, col);
        return p != null && p.getType() == PieceType.ROOK && p.getColor() == color && !p.hasMoved();
    }
}
