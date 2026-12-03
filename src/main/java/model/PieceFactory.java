package model;

/**
 * Factory pattern: tạo quân cờ theo loại + màu.
 * Dùng khi dựng bàn cờ ban đầu, khi phong cấp và khi copy quân.
 * (Bản tạm của Nhân - Trình có thể mở rộng, giữ nguyên chữ ký {@code create}.)
 */
public final class PieceFactory {
    private PieceFactory() {
    }

    public static Piece create(PieceType type, Color color) {
        switch (type) {
            case KING:
                return new King(color);
            case QUEEN:
                return new Queen(color);
            case ROOK:
                return new Rook(color);
            case BISHOP:
                return new Bishop(color);
            case KNIGHT:
                return new Knight(color);
            case PAWN:
                return new Pawn(color);
            default:
                throw new IllegalArgumentException("Loại quân không hợp lệ: " + type);
        }
    }
}
