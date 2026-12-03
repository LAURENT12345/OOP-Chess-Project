package model;

/**
 * Tọa độ một ô trên bàn cờ.
 * <p>
 * Quy ước: {@code row = 0} là hàng 8 (phía quân Đen, trên cùng màn hình),
 * {@code row = 7} là hàng 1 (phía quân Trắng); {@code col = 0} là cột a, {@code col = 7} là cột h.
 * Ví dụ "e2" ↔ (row 6, col 4).
 * (Bản tạm của Nhân để engine biên dịch được - Trình có thể thay/mở rộng nhưng giữ nguyên quy ước.)
 */
public final class Position {
    public static final int SIZE = 8;

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Ô này có nằm trong bàn cờ 8x8 không. */
    public boolean isValid() {
        return isInside(row, col);
    }

    /** Kiểm tra (row, col) có nằm trong bàn cờ không. */
    public static boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /** Ô cách ô này (dRow, dCol); có thể nằm ngoài bàn, hãy kiểm tra {@link #isValid()}. */
    public Position offset(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    /** Đọc tọa độ dạng "e2". */
    public static Position fromAlgebraic(String s) {
        if (s == null || s.length() != 2) {
            throw new IllegalArgumentException("Tọa độ không hợp lệ: " + s);
        }
        int col = Character.toLowerCase(s.charAt(0)) - 'a';
        int rank = s.charAt(1) - '0';
        Position p = new Position(SIZE - rank, col);
        if (!p.isValid()) {
            throw new IllegalArgumentException("Tọa độ không hợp lệ: " + s);
        }
        return p;
    }

    /** Ghi tọa độ dạng "e2". */
    public String toAlgebraic() {
        return "" + (char) ('a' + col) + (SIZE - row);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return 31 * row + col;
    }

    @Override
    public String toString() {
        return isValid() ? toAlgebraic() : "(" + row + "," + col + ")";
    }
}
