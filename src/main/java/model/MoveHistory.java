package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Danh sách các nước đã đi trong ván (theo thứ tự). Dùng để hiện bảng nước đi và lưu ván.
 */
public class MoveHistory {
    private final List<Move> moves = new ArrayList<>();
    private final Color firstMover;

    /** Lịch sử của ván bắt đầu với quân Trắng đi trước. */
    public MoveHistory() {
        this(Color.WHITE);
    }

    /** @param firstMover bên đi nước đầu tiên (khác Trắng khi dựng ván từ thế cờ có sẵn) */
    public MoveHistory(Color firstMover) {
        this.firstMover = firstMover;
    }

    public void add(Move move) {
        moves.add(move);
    }

    /** Bỏ nước cuối cùng (khi Undo). Trả về null nếu rỗng. */
    public Move removeLast() {
        return moves.isEmpty() ? null : moves.remove(moves.size() - 1);
    }

    public void clear() {
        moves.clear();
    }

    public int size() {
        return moves.size();
    }

    public boolean isEmpty() {
        return moves.isEmpty();
    }

    public Move get(int index) {
        return moves.get(index);
    }

    public Move getLast() {
        return moves.isEmpty() ? null : moves.get(moves.size() - 1);
    }

    /** Bản sao chỉ đọc của danh sách nước. */
    public List<Move> asList() {
        return Collections.unmodifiableList(new ArrayList<>(moves));
    }

    /**
     * Các dòng hiển thị theo cặp nước, ví dụ {@code "1. e2-e4   e7-e5"}.
     * Nếu Đen đi trước thì dòng đầu là {@code "1. ...   e7-e5"}.
     */
    public List<String> toDisplayLines() {
        List<String> lines = new ArrayList<>();
        int number = 1;
        int i = 0;
        if (firstMover == Color.BLACK && !moves.isEmpty()) {
            lines.add(number + ". ...   " + moves.get(0));
            number++;
            i = 1;
        }
        for (; i < moves.size(); i += 2) {
            String line = number + ". " + moves.get(i);
            if (i + 1 < moves.size()) {
                line += "   " + moves.get(i + 1);
            }
            lines.add(line);
            number++;
        }
        return lines;
    }

    /** Các nước dạng tọa độ cách nhau bởi dấu cách, ví dụ {@code "e2e4 e7e5"} (dùng để lưu file). */
    public String toCoordinateString() {
        StringBuilder sb = new StringBuilder();
        for (Move m : moves) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(m.toCoordinate());
        }
        return sb.toString();
    }
}
