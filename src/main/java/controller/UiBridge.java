package controller;

import model.Color;
import model.PieceType;

import java.util.function.Consumer;

/**
 * Những việc controller cần giao diện làm hộ. Controller không biết giao diện cụ thể, nên có thể
 * kiểm thử bằng một UiBridge giả; {@code view.ConsoleView} cài đặt bản thật.
 */
public interface UiBridge {
    /** Loại thông báo popup. */
    enum Announcement { CHECK, GAME_OVER, INFO }

    /** Trạng thái đã đổi (quân, lượt, chọn ô...), cần vẽ lại. */
    void refresh();

    /** Hỏi người chơi muốn phong cấp thành quân nào; gọi {@code callback} với lựa chọn. */
    void askPromotion(Color color, Consumer<PieceType> callback);

    /** Hỏi {@code responder} có đồng ý hòa không; gọi {@code callback(true/false)}. */
    void askDrawResponse(Color responder, Consumer<Boolean> callback);

    /** Hiện popup (chiếu, chiếu hết, hòa, thắng, thông tin). */
    void announce(Announcement kind, String title, String message);

    /** Chạy {@code task} sau {@code delayMillis} mili giây trên luồng giao diện. */
    void schedule(long delayMillis, Runnable task);
}
