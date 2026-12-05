package model;

/**
 * Màu quân cờ.
 */
public enum Color {
    WHITE("Trắng"),
    BLACK("Đen");

    private final String displayName;

    Color(String displayName) {
        this.displayName = displayName;
    }

    /** Màu của đối thủ. */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Tên hiển thị tiếng Việt cho GUI. */
    public String getDisplayName() {
        return displayName;
    }
}
