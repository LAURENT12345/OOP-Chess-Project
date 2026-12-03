package model;

/**
 * Loại quân cờ, kèm giá trị điểm (dùng cho bot greedy) và ký hiệu (dùng cho FEN / lưu file).
 * (Bản tạm của Nhân để engine biên dịch được - Trình có thể thay/mở rộng.)
 */
public enum PieceType {
    KING(0, 'K'),
    QUEEN(9, 'Q'),
    ROOK(5, 'R'),
    BISHOP(3, 'B'),
    KNIGHT(3, 'N'),
    PAWN(1, 'P');

    private final int value;
    private final char symbol;

    PieceType(int value, char symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    /** Giá trị điểm của quân (Tốt 1, Mã/Tượng 3, Xe 5, Hậu 9, Vua 0). */
    public int getValue() {
        return value;
    }

    /** Ký hiệu chữ in hoa: K, Q, R, B, N, P. */
    public char getSymbol() {
        return symbol;
    }

    /** Tìm loại quân theo ký hiệu (không phân biệt hoa/thường). */
    public static PieceType fromSymbol(char c) {
        char up = Character.toUpperCase(c);
        for (PieceType t : values()) {
            if (t.symbol == up) {
                return t;
            }
        }
        throw new IllegalArgumentException("Ký hiệu quân không hợp lệ: " + c);
    }
}
