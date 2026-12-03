package logic;

/** Trạng thái của ván cờ. */
public enum GameStatus {
    /** Đang chơi bình thường. */
    ONGOING(false),
    /** Bên đến lượt đang bị chiếu (vẫn còn nước đi). */
    CHECK(false),
    /** Chiếu hết: bên đến lượt thua. */
    CHECKMATE(true),
    /** Hết nước đi nhưng không bị chiếu: hòa. */
    STALEMATE(true),
    /** Hòa do hai bên đồng ý. */
    DRAW(true),
    /** Một bên đầu hàng. */
    RESIGNED(true),
    /** Một bên hết giờ. */
    TIMEOUT(true);

    private final boolean over;

    GameStatus(boolean over) {
        this.over = over;
    }

    /** Ván đã kết thúc chưa. */
    public boolean isOver() {
        return over;
    }
}
