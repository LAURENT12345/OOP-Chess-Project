package logic;

/**
 * Observer pattern: đối tượng muốn được báo khi ván cờ thay đổi (GUI, controller...).
 * {@link Game} là Subject; nó gọi {@link #onGameChanged} sau mỗi nước đi, Undo/Redo
 * và khi ván kết thúc (đầu hàng, hết giờ, hòa).
 */
public interface GameObserver {
    void onGameChanged(Game game);
}
