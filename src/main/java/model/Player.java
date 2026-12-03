package model;

/**
 * Người chơi: tên, màu quân, thời gian còn lại (mili giây).
 * (Bản tạm tối thiểu của Nhân để Game có chỗ gắn người chơi - Trình mở rộng cho đồng hồ.)
 */
public class Player {
    private final String name;
    private final Color color;
    private long timeLeftMillis;

    public Player(String name, Color color) {
        this(name, color, 0);
    }

    public Player(String name, Color color, long timeLeftMillis) {
        this.name = name;
        this.color = color;
        this.timeLeftMillis = timeLeftMillis;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public long getTimeLeftMillis() {
        return timeLeftMillis;
    }

    public void setTimeLeftMillis(long timeLeftMillis) {
        this.timeLeftMillis = Math.max(0, timeLeftMillis);
    }

    /** Trừ thời gian đã dùng. Trả về true nếu hết giờ (còn 0). */
    public boolean spendTime(long millis) {
        setTimeLeftMillis(timeLeftMillis - millis);
        return timeLeftMillis == 0;
    }
}
