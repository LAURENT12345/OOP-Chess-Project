package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import logic.Game;
import model.Color;

/**
 * Panel bên phải bàn cờ: người chơi + đồng hồ, trạng thái ván, danh sách nước đi và các nút
 * chức năng (Hoàn tác / Làm lại / Đề nghị hòa / Đầu hàng / Ván mới / Menu / Lưu / Tải).
 */
public class InfoPanel extends VBox {
    /** Các việc cần MainFrame làm (đổi màn hình, hộp thoại chọn file, hỏi xác nhận). */
    public interface Actions {
        void requestNewGame();

        void requestMenu();

        void requestSave();

        void requestLoad();
    }

    private final GameController controller;
    private final PlayerCard topCard = new PlayerCard();
    private final PlayerCard bottomCard = new PlayerCard();
    private final Label status = new Label();
    private final MoveListPanel moveList = new MoveListPanel();
    private final Button undo = new Button("Hoàn tác");
    private final Button redo = new Button("Làm lại");
    private final Button draw = new Button("Đề nghị hòa");
    private final Button resign = new Button("Đầu hàng");

    public InfoPanel(GameController controller, Actions actions) {
        this.controller = controller;
        getStyleClass().add("info-panel");
        setSpacing(12);
        setPadding(new Insets(16));
        setPrefWidth(340);
        setMinWidth(300);

        status.getStyleClass().add("status");
        status.setWrapText(true);
        status.setMinHeight(48);

        VBox.setVgrow(moveList, Priority.ALWAYS);

        undo.setOnAction(e -> controller.undo());
        redo.setOnAction(e -> controller.redo());
        draw.setOnAction(e -> controller.offerDraw());
        resign.setOnAction(e -> controller.resign());
        Button newGame = new Button("Ván mới");
        newGame.setOnAction(e -> actions.requestNewGame());
        Button menu = new Button("Về menu");
        menu.setOnAction(e -> actions.requestMenu());
        Button save = new Button("Lưu ván");
        save.setOnAction(e -> actions.requestSave());
        Button load = new Button("Tải ván");
        load.setOnAction(e -> actions.requestLoad());
        resign.getStyleClass().add("danger");
        newGame.getStyleClass().add("primary");

        GridPane buttons = new GridPane();
        buttons.setHgap(8);
        buttons.setVgap(8);
        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        buttons.getColumnConstraints().addAll(half, half);
        Button[][] layout = {{undo, redo}, {draw, resign}, {newGame, menu}, {save, load}};
        for (int r = 0; r < layout.length; r++) {
            for (int c = 0; c < layout[r].length; c++) {
                layout[r][c].setMaxWidth(Double.MAX_VALUE);
                GridPane.setHgrow(layout[r][c], Priority.ALWAYS);
                buttons.add(layout[r][c], c, r);
            }
        }

        getChildren().addAll(topCard, status, moveList, buttons, bottomCard);
        update();
    }

    /** Cập nhật theo trạng thái hiện tại của ván (gọi sau mỗi thay đổi). */
    public void update() {
        Game game = controller.getGame();
        if (game == null) {
            return;
        }
        // Người chơi ở phía dưới bàn cờ cũng ở thẻ phía dưới.
        Color bottom = controller.isFlipped() ? Color.BLACK : Color.WHITE;
        bindCard(bottomCard, bottom);
        bindCard(topCard, bottom.opposite());

        status.setText(controller.getStatusText());
        moveList.update(game.getHistory());

        boolean over = game.isOver();
        undo.setDisable(!controller.canUndo());
        redo.setDisable(!controller.canRedo());
        draw.setDisable(over);
        resign.setDisable(over);
        updateClocks();
    }

    private void bindCard(PlayerCard card, Color color) {
        card.setPlayer(controller.getPlayerName(color), color == Color.WHITE);
        card.setActive(!controller.getGame().isOver() && controller.getGame().getTurn() == color);
    }

    /** Chỉ cập nhật đồng hồ (gọi mỗi 100 ms). */
    public void updateClocks() {
        if (controller.getGame() == null) {
            return;
        }
        Color bottom = controller.isFlipped() ? Color.BLACK : Color.WHITE;
        setClock(bottomCard, bottom);
        setClock(topCard, bottom.opposite());
    }

    private void setClock(PlayerCard card, Color color) {
        long left = controller.getGame().getPlayer(color).getTimeLeftMillis();
        boolean low = controller.getClock().isEnabled() && left <= 30_000;
        card.setClock(controller.getClock().format(color), low);
    }
}
