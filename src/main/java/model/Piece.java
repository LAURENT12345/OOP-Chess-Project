package model;

import java.util.List;

/**
 * Lớp cha của mọi quân cờ.
 * <p>
 * Mỗi quân chỉ biết cách đi của mình ({@link #getPseudoLegalMoves}). Việc loại bỏ các nước
 * làm Vua bị chiếu nằm ở {@code logic.Rules}.
 */
public abstract class Piece {
    protected final Color color;
    protected final PieceType type;
    private boolean moved;

    protected Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    /** Quân đã từng di chuyển chưa (cần cho nhập thành và tốt đi 2 ô). */
    public boolean hasMoved() {
        return moved;
    }

    public void setMoved(boolean moved) {
        this.moved = moved;
    }

    /**
     * Các nước đi theo cách đi của quân (chưa kiểm tra Vua của mình có bị chiếu hay không).
     *
     * @param board bàn cờ hiện tại
     * @param from  ô quân đang đứng
     */
    public abstract List<Move> getPseudoLegalMoves(Board board, Position from);

    /** Bản sao độc lập (dùng khi giả lập nước đi trên bàn cờ copy). */
    public Piece copy() {
        Piece p = PieceFactory.create(type, color);
        p.moved = moved;
        return p;
    }

    /** Ký hiệu 1 ký tự: chữ hoa cho Trắng, chữ thường cho Đen (giống FEN). */
    public char getSymbol() {
        char c = type.getSymbol();
        return color == Color.WHITE ? c : Character.toLowerCase(c);
    }

    @Override
    public String toString() {
        return color + " " + type;
    }

    /** Thêm các nước đi theo một hướng cho tới khi gặp quân cản (quân đi dài: Xe, Tượng, Hậu). */
    protected void addSlidingMoves(Board board, Position from, int dRow, int dCol, List<Move> moves) {
        int r = from.getRow() + dRow;
        int c = from.getCol() + dCol;
        while (Position.isInside(r, c)) {
            Piece target = board.getPiece(r, c);
            Position to = new Position(r, c);
            if (target == null) {
                moves.add(Move.normal(from, to, this, null));
            } else {
                if (target.getColor() != color) {
                    moves.add(Move.normal(from, to, this, target));
                }
                break;
            }
            r += dRow;
            c += dCol;
        }
    }

    /** Thêm nước đi 1 bước tới (row, col) nếu ô trống hoặc có quân đối phương (Vua, Mã). */
    protected void addStepMove(Board board, Position from, int row, int col, List<Move> moves) {
        if (!Position.isInside(row, col)) {
            return;
        }
        Piece target = board.getPiece(row, col);
        if (target == null || target.getColor() != color) {
            moves.add(Move.normal(from, new Position(row, col), this, target));
        }
    }
}
