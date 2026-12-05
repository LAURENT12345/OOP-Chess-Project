package view;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import model.PieceType;

import java.util.List;

/**
 * Bảng màu và font của giao diện (một chỗ duy nhất để chỉnh diện mạo).
 * <p>
 * Quân cờ được vẽ bằng ký tự Unicode cờ vua (U+2654..U+265F) của font hệ thống, nên không cần
 * file ảnh hay giấy phép bên thứ ba; phần tô màu và viền do {@link BoardPanel} tự vẽ.
 */
public final class Theme {
    private Theme() {
    }

    // Bàn cờ
    public static final Color LIGHT_SQUARE = Color.web("#EEEED2");
    public static final Color DARK_SQUARE = Color.web("#769656");
    public static final Color SELECTED = Color.web("#F6F669", 0.85);
    public static final Color LAST_MOVE = Color.web("#BACA2B", 0.55);
    public static final Color MOVE_HINT = Color.web("#14551E", 0.35);
    public static final Color CHECK_GLOW = Color.web("#E02020");

    // Quân cờ
    public static final Color WHITE_PIECE_FILL = Color.web("#FFFFFF");
    public static final Color WHITE_PIECE_STROKE = Color.web("#2B2B2B");
    public static final Color BLACK_PIECE_FILL = Color.web("#1E1E1E");
    public static final Color BLACK_PIECE_STROKE = Color.web("#F2F2F2");

    // Chữ tọa độ trên bàn
    public static final Color COORD_ON_LIGHT = Color.web("#769656");
    public static final Color COORD_ON_DARK = Color.web("#EEEED2");

    /** Các font có đủ ký tự quân cờ, thử lần lượt (Windows, macOS, Linux). */
    private static final List<String> PIECE_FONTS = List.of(
            "Segoe UI Symbol", "Apple Symbols", "DejaVu Sans", "FreeSerif", "Noto Sans Symbols2", "Arial Unicode MS");

    private static String pieceFontFamily;

    /** Font vẽ quân cờ với kích thước {@code size} (pixel). */
    public static Font pieceFont(double size) {
        if (pieceFontFamily == null) {
            List<String> installed = Font.getFamilies();
            pieceFontFamily = "System";
            for (String name : PIECE_FONTS) {
                if (installed.contains(name)) {
                    pieceFontFamily = name;
                    break;
                }
            }
        }
        return Font.font(pieceFontFamily, size);
    }

    /**
     * Ký tự quân cờ. Dùng bộ ký tự "đặc" cho cả hai màu (rồi tô trắng/đen). Không thêm U+FE0E
     * vì trên Windows nó hiện thành ô vuông cạnh quân cờ.
     */
    public static String glyph(PieceType type) {
        switch (type) {
            case KING:
                return "♚";
            case QUEEN:
                return "♛";
            case ROOK:
                return "♜";
            case BISHOP:
                return "♝";
            case KNIGHT:
                return "♞";
            default:
                return "♟";
        }
    }
}
