package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Bàn cờ 8x8. Chỉ lưu vị trí quân và ô bắt tốt qua đường; luật chơi nằm ở {@code logic}.
 * <p>
 * {@link #applyMove(Move)} và {@link #undoMove} là hai thao tác đối xứng, được
 * {@code logic.MoveCommand} dùng để thực hiện / hoàn tác nước đi.
 */
public class Board {
    private final Piece[][] grid = new Piece[Position.SIZE][Position.SIZE];
    /** Ô "ở giữa" của nước đi 2 ô vừa rồi của Tốt (null nếu nước vừa rồi không phải vậy). */
    private Position enPassantTarget;

    public Board() {
    }

    // ---------- Truy cập ô ----------

    public Piece getPiece(int row, int col) {
        return grid[row][col];
    }

    public Piece getPiece(Position pos) {
        return grid[pos.getRow()][pos.getCol()];
    }

    public void setPiece(Position pos, Piece piece) {
        grid[pos.getRow()][pos.getCol()] = piece;
    }

    public Piece removePiece(Position pos) {
        Piece p = grid[pos.getRow()][pos.getCol()];
        grid[pos.getRow()][pos.getCol()] = null;
        return p;
    }

    public boolean isEmpty(int row, int col) {
        return grid[row][col] == null;
    }

    public boolean isEmpty(Position pos) {
        return isEmpty(pos.getRow(), pos.getCol());
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position enPassantTarget) {
        this.enPassantTarget = enPassantTarget;
    }

    // ---------- Dựng bàn ----------

    /** Xóa sạch bàn cờ. */
    public void clear() {
        for (int r = 0; r < Position.SIZE; r++) {
            for (int c = 0; c < Position.SIZE; c++) {
                grid[r][c] = null;
            }
        }
        enPassantTarget = null;
    }

    /** Xếp quân ở vị trí ban đầu (dùng {@link PieceFactory}). */
    public void setupInitialPosition() {
        clear();
        PieceType[] backRank = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };
        for (int c = 0; c < Position.SIZE; c++) {
            grid[0][c] = PieceFactory.create(backRank[c], Color.BLACK);
            grid[1][c] = PieceFactory.create(PieceType.PAWN, Color.BLACK);
            grid[6][c] = PieceFactory.create(PieceType.PAWN, Color.WHITE);
            grid[7][c] = PieceFactory.create(backRank[c], Color.WHITE);
        }
    }

    // ---------- Truy vấn ----------

    /** Vị trí Vua của màu {@code color}, hoặc null nếu không có. */
    public Position findKing(Color color) {
        for (int r = 0; r < Position.SIZE; r++) {
            for (int c = 0; c < Position.SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getType() == PieceType.KING && p.getColor() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

    /** Vị trí tất cả quân của một màu. */
    public List<Position> getPiecePositions(Color color) {
        List<Position> result = new ArrayList<>();
        for (int r = 0; r < Position.SIZE; r++) {
            for (int c = 0; c < Position.SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    result.add(new Position(r, c));
                }
            }
        }
        return result;
    }

    /** Bản sao sâu (quân cũng được copy) để giả lập nước đi mà không ảnh hưởng bàn thật. */
    public Board copy() {
        Board b = new Board();
        for (int r = 0; r < Position.SIZE; r++) {
            for (int c = 0; c < Position.SIZE; c++) {
                if (grid[r][c] != null) {
                    b.grid[r][c] = grid[r][c].copy();
                }
            }
        }
        b.enPassantTarget = enPassantTarget;
        return b;
    }

    // ---------- Thực hiện / hoàn tác nước đi ----------

    /**
     * Thực hiện nước đi (không kiểm tra hợp lệ). Chỉ dùng tọa độ và cờ của {@code move},
     * nên chạy được cả trên bản copy của bàn cờ.
     */
    public void applyMove(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = removePiece(from);

        if (move.isEnPassant()) {
            removePiece(move.getCapturedPosition());
        }

        if (move.isCastling()) {
            int row = from.getRow();
            int rookFrom = move.isKingSideCastling() ? 7 : 0;
            int rookTo = move.isKingSideCastling() ? 5 : 3;
            Piece rook = grid[row][rookFrom];
            grid[row][rookFrom] = null;
            grid[row][rookTo] = rook;
            if (rook != null) {
                rook.setMoved(true);
            }
        }

        if (move.isPromotion()) {
            Piece promoted = PieceFactory.create(move.getPromotion(), piece.getColor());
            promoted.setMoved(true);
            setPiece(to, promoted);
        } else {
            setPiece(to, piece);
        }
        piece.setMoved(true);

        // Ô bắt tốt qua đường chỉ có hiệu lực ngay sau nước đi 2 ô của Tốt.
        enPassantTarget = null;
        if (piece.getType() == PieceType.PAWN && Math.abs(to.getRow() - from.getRow()) == 2) {
            enPassantTarget = new Position((from.getRow() + to.getRow()) / 2, from.getCol());
        }
    }

    /**
     * Hoàn tác {@link #applyMove} trên bàn cờ thật (dùng chính đối tượng quân trong {@code move}).
     *
     * @param movedBefore       quân đi đã từng di chuyển trước nước này chưa
     * @param previousEnPassant ô bắt tốt qua đường trước nước này
     */
    public void undoMove(Move move, boolean movedBefore, Position previousEnPassant) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = move.getPiece();

        removePiece(to);
        setPiece(from, piece);
        piece.setMoved(movedBefore);

        if (move.isEnPassant()) {
            setPiece(move.getCapturedPosition(), move.getCaptured());
        } else if (move.getCaptured() != null) {
            setPiece(to, move.getCaptured());
        }

        if (move.isCastling()) {
            int row = from.getRow();
            int rookFrom = move.isKingSideCastling() ? 7 : 0;
            int rookTo = move.isKingSideCastling() ? 5 : 3;
            Piece rook = grid[row][rookTo];
            grid[row][rookTo] = null;
            grid[row][rookFrom] = rook;
            if (rook != null) {
                rook.setMoved(false); // điều kiện nhập thành: Xe chưa từng đi
            }
        }

        enPassantTarget = previousEnPassant;
    }

    /** In bàn cờ dạng text (tiện debug). */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < Position.SIZE; r++) {
            sb.append(Position.SIZE - r).append(' ');
            for (int c = 0; c < Position.SIZE; c++) {
                Piece p = grid[r][c];
                sb.append(p == null ? '.' : p.getSymbol()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}
