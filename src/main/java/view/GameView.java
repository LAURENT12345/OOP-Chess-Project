package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;

/** Màn hình ván cờ: bàn cờ ở giữa, panel thông tin bên phải. */
public class GameView extends BorderPane {
    private final BoardPanel board;
    private final InfoPanel info;

    public GameView(GameController controller, InfoPanel.Actions actions) {
        getStyleClass().add("game-view");
        board = new BoardPanel(controller);
        info = new InfoPanel(controller, actions);
        BorderPane.setMargin(board, new Insets(20));
        setCenter(board);
        setRight(info);
    }

    /** Vẽ lại bàn cờ và panel thông tin. */
    public void update() {
        board.redraw();
        info.update();
    }

    public void updateClocks() {
        info.updateClocks();
    }
}
