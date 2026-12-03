package model;

import java.util.Objects;

/**
 * Một nước đi (bất biến). Gồm ô đi, ô đến, quân đi, quân bị ăn và các cờ nước đặc biệt.
 * <p>
 * Hai nước được coi là bằng nhau khi cùng ô đi, ô đến, quân phong cấp và loại nước đặc biệt
 * (không so sánh đối tượng quân), nên GUI có thể tự dựng một Move để tra trong danh sách hợp lệ.
 */
public final class Move {
    private final Position from;
    private final Position to;
    private final Piece piece;
    private final Piece captured;
    private final PieceType promotion;
    private final boolean castling;
    private final boolean enPassant;

    private Move(Position from, Position to, Piece piece, Piece captured,
                 PieceType promotion, boolean castling, boolean enPassant) {
        this.from = from;
        this.to = to;
        this.piece = piece;
        this.captured = captured;
        this.promotion = promotion;
        this.castling = castling;
        this.enPassant = enPassant;
    }

    /** Nước đi thường (có thể ăn quân nếu captured != null). */
    public static Move normal(Position from, Position to, Piece piece, Piece captured) {
        return new Move(from, to, piece, captured, null, false, false);
    }

    /** Nước tốt đi tới hàng cuối và phong cấp thành {@code promotion}. */
    public static Move promotion(Position from, Position to, Piece pawn, Piece captured, PieceType promotion) {
        return new Move(from, to, pawn, captured, promotion, false, false);
    }

    /** Nhập thành: ghi nhận nước đi của Vua (from -> to cách 2 ô). */
    public static Move castling(Position from, Position to, Piece king) {
        return new Move(from, to, king, null, null, true, false);
    }

    /** Bắt tốt qua đường: quân bị ăn nằm cùng hàng với ô đi, cùng cột với ô đến. */
    public static Move enPassant(Position from, Position to, Piece pawn, Piece capturedPawn) {
        return new Move(from, to, pawn, capturedPawn, null, false, true);
    }

    /** Dựng Move "rỗng" để tra cứu (so sánh bằng equals) trong danh sách nước hợp lệ. */
    public static Move lookup(Position from, Position to, PieceType promotion) {
        return new Move(from, to, null, null, promotion, false, false);
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    /** Quân đi (với phong cấp: quân Tốt trước khi phong). */
    public Piece getPiece() {
        return piece;
    }

    /** Quân bị ăn, hoặc null nếu không ăn quân. */
    public Piece getCaptured() {
        return captured;
    }

    /** Loại quân được phong, hoặc null nếu không phải nước phong cấp. */
    public PieceType getPromotion() {
        return promotion;
    }

    public boolean isCastling() {
        return castling;
    }

    public boolean isEnPassant() {
        return enPassant;
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotion != null;
    }

    /** Vị trí quân bị ăn (khác ô đến khi bắt tốt qua đường). */
    public Position getCapturedPosition() {
        return enPassant ? new Position(from.getRow(), to.getCol()) : to;
    }

    /** Nhập thành bên cánh Vua (gần) hay không. */
    public boolean isKingSideCastling() {
        return castling && to.getCol() > from.getCol();
    }

    /** Dạng ngắn gọn để lưu file: "e2e4", "e7e8q". Đọc lại bằng {@code Game.makeMove(String)}. */
    public String toCoordinate() {
        String s = from.toAlgebraic() + to.toAlgebraic();
        if (promotion != null) {
            s += Character.toLowerCase(promotion.getSymbol());
        }
        return s;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move)) {
            return false;
        }
        Move m = (Move) o;
        return from.equals(m.from) && to.equals(m.to) && promotion == m.promotion
                && castling == m.castling && enPassant == m.enPassant;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, promotion);
    }

    /** Hiển thị trong danh sách nước đi: "e2-e4", "e4xd5", "O-O", "e7-e8=Q". */
    @Override
    public String toString() {
        if (castling) {
            return isKingSideCastling() ? "O-O" : "O-O-O";
        }
        String s = from.toAlgebraic() + (isCapture() ? "x" : "-") + to.toAlgebraic();
        if (promotion != null) {
            s += "=" + promotion.getSymbol();
        }
        return s;
    }
}
