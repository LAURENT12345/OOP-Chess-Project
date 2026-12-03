package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Quân Tốt: đi thẳng 1 ô (2 ô ở nước đầu), ăn chéo, bắt tốt qua đường, phong cấp.
 * Quân Trắng đi về phía row giảm, quân Đen đi về phía row tăng.
 */
public class Pawn extends Piece {
    /** Các loại quân có thể phong cấp. */
    public static final PieceType[] PROMOTION_TYPES = {
        PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    /** Hướng đi theo row: -1 cho Trắng, +1 cho Đen. */
    public static int forward(Color color) {
        return color == Color.WHITE ? -1 : 1;
    }

    /** Hàng xuất phát của Tốt. */
    public static int startRow(Color color) {
        return color == Color.WHITE ? 6 : 1;
    }

    /** Hàng phong cấp. */
    public static int promotionRow(Color color) {
        return color == Color.WHITE ? 0 : 7;
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        int dir = forward(color);
        int row = from.getRow();
        int col = from.getCol();
        int nextRow = row + dir;
        if (!Position.isInside(nextRow, col)) {
            return moves;
        }

        // Đi thẳng 1 ô, và 2 ô từ hàng xuất phát (cả hai ô phải trống).
        if (board.isEmpty(nextRow, col)) {
            addMoveOrPromotions(from, new Position(nextRow, col), null, moves);
            if (row == startRow(color) && board.isEmpty(row + 2 * dir, col)) {
                moves.add(Move.normal(from, new Position(row + 2 * dir, col), this, null));
            }
        }

        // Ăn chéo và bắt tốt qua đường.
        for (int dc = -1; dc <= 1; dc += 2) {
            int c = col + dc;
            if (!Position.isInside(nextRow, c)) {
                continue;
            }
            Position to = new Position(nextRow, c);
            Piece target = board.getPiece(nextRow, c);
            if (target != null && target.getColor() != color) {
                addMoveOrPromotions(from, to, target, moves);
            } else if (target == null && to.equals(board.getEnPassantTarget())) {
                Piece victim = board.getPiece(row, c);
                if (victim != null && victim.getType() == PieceType.PAWN && victim.getColor() != color) {
                    moves.add(Move.enPassant(from, to, this, victim));
                }
            }
        }
        return moves;
    }

    /** Nếu tới hàng cuối thì sinh 4 nước phong cấp, ngược lại sinh nước thường. */
    private void addMoveOrPromotions(Position from, Position to, Piece captured, List<Move> moves) {
        if (to.getRow() == promotionRow(color)) {
            for (PieceType t : PROMOTION_TYPES) {
                moves.add(Move.promotion(from, to, this, captured, t));
            }
        } else {
            moves.add(Move.normal(from, to, this, captured));
        }
    }
}
