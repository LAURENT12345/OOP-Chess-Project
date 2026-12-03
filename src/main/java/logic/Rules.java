package logic;

import model.Board;
import model.Color;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Luật chơi: phát hiện chiếu và sinh nước đi hợp lệ.
 * Lớp tiện ích (chỉ có phương thức static), không giữ trạng thái.
 */
public final class Rules {
    private static final int[][] KNIGHT = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };
    private static final int[][] KING = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };
    private static final int[][] STRAIGHT = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final int[][] DIAGONAL = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    private Rules() {
    }

    /** Ô {@code target} có đang bị quân của màu {@code attacker} tấn công không. */
    public static boolean isSquareAttacked(Board board, Position target, Color attacker) {
        int row = target.getRow();
        int col = target.getCol();

        // Tốt: Tốt Trắng ở dưới ô đích (row+1) tấn công lên, Tốt Đen ở trên (row-1) tấn công xuống.
        int pawnRow = attacker == Color.WHITE ? row + 1 : row - 1;
        for (int dc = -1; dc <= 1; dc += 2) {
            if (isPiece(board, pawnRow, col + dc, attacker, PieceType.PAWN)) {
                return true;
            }
        }
        for (int[] o : KNIGHT) {
            if (isPiece(board, row + o[0], col + o[1], attacker, PieceType.KNIGHT)) {
                return true;
            }
        }
        for (int[] o : KING) {
            if (isPiece(board, row + o[0], col + o[1], attacker, PieceType.KING)) {
                return true;
            }
        }
        return isAttackedAlong(board, row, col, attacker, STRAIGHT, PieceType.ROOK)
                || isAttackedAlong(board, row, col, attacker, DIAGONAL, PieceType.BISHOP);
    }

    private static boolean isPiece(Board board, int row, int col, Color color, PieceType type) {
        if (!Position.isInside(row, col)) {
            return false;
        }
        Piece p = board.getPiece(row, col);
        return p != null && p.getColor() == color && p.getType() == type;
    }

    /** Quét theo từng hướng; gặp quân đầu tiên là {@code slider} hoặc Hậu của {@code attacker} thì bị tấn công. */
    private static boolean isAttackedAlong(Board board, int row, int col, Color attacker,
                                           int[][] directions, PieceType slider) {
        for (int[] d : directions) {
            int r = row + d[0];
            int c = col + d[1];
            while (Position.isInside(r, c)) {
                Piece p = board.getPiece(r, c);
                if (p != null) {
                    if (p.getColor() == attacker
                            && (p.getType() == slider || p.getType() == PieceType.QUEEN)) {
                        return true;
                    }
                    break;
                }
                r += d[0];
                c += d[1];
            }
        }
        return false;
    }

    /** Vua của {@code color} có đang bị chiếu không. */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.findKing(color);
        return king != null && isSquareAttacked(board, king, color.opposite());
    }

    /** Nước đi hợp lệ của quân đang đứng ở {@code from} (rỗng nếu ô trống). */
    public static List<Move> getLegalMoves(Board board, Position from) {
        Piece piece = board.getPiece(from);
        List<Move> legal = new ArrayList<>();
        if (piece == null) {
            return legal;
        }
        Color color = piece.getColor();
        for (Move move : piece.getPseudoLegalMoves(board, from)) {
            if (move.isCastling() && !canCastle(board, move, color)) {
                continue;
            }
            // Giả lập nước đi trên bản copy, loại nước làm Vua của mình bị chiếu.
            Board copy = board.copy();
            copy.applyMove(move);
            if (!isInCheck(copy, color)) {
                legal.add(move);
            }
        }
        return legal;
    }

    /** Điều kiện nhập thành liên quan tới chiếu: Vua không đang bị chiếu và không đi qua ô bị chiếu. */
    private static boolean canCastle(Board board, Move castling, Color color) {
        Color enemy = color.opposite();
        Position from = castling.getFrom();
        if (isSquareAttacked(board, from, enemy)) {
            return false;
        }
        Position passed = new Position(from.getRow(), (from.getCol() + castling.getTo().getCol()) / 2);
        // Ô đích được kiểm tra chung ở bước giả lập (Vua không được kết thúc ở ô bị chiếu).
        return !isSquareAttacked(board, passed, enemy);
    }

    /** Mọi nước hợp lệ của một bên. */
    public static List<Move> getAllLegalMoves(Board board, Color color) {
        List<Move> all = new ArrayList<>();
        for (Position pos : board.getPiecePositions(color)) {
            all.addAll(getLegalMoves(board, pos));
        }
        return all;
    }

    /** Bên {@code color} còn nước đi hợp lệ nào không. */
    public static boolean hasAnyLegalMove(Board board, Color color) {
        for (Position pos : board.getPiecePositions(color)) {
            if (!getLegalMoves(board, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Tổng giá trị quân (Tốt 1, Mã/Tượng 3, Xe 5, Hậu 9) của một bên, dùng để so sánh thế trận. */
    public static int material(Board board, Color color) {
        int total = 0;
        for (Position pos : board.getPiecePositions(color)) {
            total += board.getPiece(pos).getType().getValue();
        }
        return total;
    }
}
