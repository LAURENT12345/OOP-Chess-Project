package controller;

import model.Color;

/** Thiết lập của một ván: chế độ, tên người chơi, màu của người (khi chơi với máy), thời gian mỗi bên. */
public class GameSettings {
    private GameMode mode = GameMode.TWO_PLAYERS;
    private Color humanColor = Color.WHITE;
    private String whiteName = "Trắng";
    private String blackName = "Đen";
    /** Thời gian mỗi bên (mili giây); 0 = không giới hạn. */
    private long timeMillis = 0;

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    /** Màu quân của người chơi khi đấu với máy (máy cầm màu còn lại). */
    public Color getHumanColor() {
        return humanColor;
    }

    public void setHumanColor(Color humanColor) {
        this.humanColor = humanColor;
    }

    public String getWhiteName() {
        return whiteName;
    }

    public void setWhiteName(String whiteName) {
        this.whiteName = blankToDefault(whiteName, "Trắng");
    }

    public String getBlackName() {
        return blackName;
    }

    public void setBlackName(String blackName) {
        this.blackName = blankToDefault(blackName, "Đen");
    }

    public long getTimeMillis() {
        return timeMillis;
    }

    public void setTimeMillis(long timeMillis) {
        this.timeMillis = Math.max(0, timeMillis);
    }

    private static String blankToDefault(String s, String fallback) {
        return s == null || s.trim().isEmpty() ? fallback : s.trim();
    }
}
