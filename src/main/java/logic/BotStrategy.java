package logic;

import model.Move;

/**
 * Strategy pattern: một cách chọn nước đi cho máy. {@code GameController} chỉ biết interface này,
 * nên đổi độ khó chỉ cần đổi đối tượng chiến lược.
 */
public interface BotStrategy {
    /** Tên hiển thị của chiến lược. */
    String getName();

    /**
     * Chọn nước đi cho bên đang đến lượt.
     *
     * @return một nước hợp lệ, hoặc null nếu không còn nước đi
     */
    Move chooseMove(Game game);
}
