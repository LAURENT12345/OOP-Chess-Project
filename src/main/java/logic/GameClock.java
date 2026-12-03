package logic;

import model.Color;
import model.Player;

/**
 * Đồng hồ cờ vua: chỉ trừ giờ của bên đang đến lượt; đổi lượt thì tự chuyển sang bên kia
 * (vì dựa vào {@link Game#getTurn()}); dừng khi ván kết thúc; báo thua khi hết giờ.
 * <p>
 * Lớp này không tự đếm giờ thực: bên ngoài (GUI) gọi {@link #tick(long)} định kỳ với thời gian
 * đã trôi qua, nên kiểm thử được mà không cần chờ giờ thật.
 */
public class GameClock {
    private final Game game;
    private final long initialMillis;

    /**
     * @param initialMillis thời gian mỗi bên, tính bằng mili giây; {@code <= 0} nghĩa là không giới hạn giờ
     */
    public GameClock(Game game, long initialMillis) {
        this(game, initialMillis, true);
    }

    /**
     * @param resetTimes true: đặt giờ mỗi bên về {@code initialMillis}; false: giữ nguyên giờ còn lại
     *                   của hai người chơi (khi tải ván đã lưu)
     */
    public GameClock(Game game, long initialMillis, boolean resetTimes) {
        this.game = game;
        this.initialMillis = Math.max(0, initialMillis);
        if (resetTimes && isEnabled()) {
            game.getPlayer(Color.WHITE).setTimeLeftMillis(this.initialMillis);
            game.getPlayer(Color.BLACK).setTimeLeftMillis(this.initialMillis);
        }
    }

    /** Có giới hạn giờ không. */
    public boolean isEnabled() {
        return initialMillis > 0;
    }

    public long getInitialMillis() {
        return initialMillis;
    }

    /**
     * Trừ {@code elapsedMillis} khỏi giờ của bên đang đến lượt.
     *
     * @return màu bên vừa hết giờ (đã bị xử thua), hoặc null nếu chưa ai hết giờ
     */
    public Color tick(long elapsedMillis) {
        if (!isEnabled() || game.isOver() || elapsedMillis <= 0) {
            return null;
        }
        Player current = game.getCurrentPlayer();
        if (current.spendTime(elapsedMillis)) {
            game.timeout(current.getColor());
            return current.getColor();
        }
        return null;
    }

    /** Thời gian còn lại của một bên, dạng "mm:ss"; "∞" nếu không giới hạn giờ. */
    public String format(Color color) {
        if (!isEnabled()) {
            return "∞";
        }
        return format(game.getPlayer(color).getTimeLeftMillis());
    }

    /** Định dạng mili giây thành "mm:ss" (làm tròn lên để không hiện 00:00 khi còn thời gian). */
    public static String format(long millis) {
        long totalSeconds = (Math.max(0, millis) + 999) / 1000;
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
