package view;

import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.MoveHistory;

import java.util.List;

/**
 * Danh sách nước đi bên cạnh bàn cờ, mỗi dòng một cặp nước: {@code 1. e2-e4   e7-e5}.
 * Tự cuộn tới nước mới nhất.
 */
public class MoveListPanel extends VBox {
    private final ListView<String> list = new ListView<>();

    public MoveListPanel() {
        Label title = new Label("Nước đi");
        title.getStyleClass().add("section-title");
        list.getStyleClass().add("move-list");
        list.setFocusTraversable(false);
        list.setPlaceholder(new Label("Chưa có nước đi"));
        VBox.setVgrow(list, Priority.ALWAYS);
        setSpacing(6);
        getChildren().addAll(title, list);
    }

    /** Cập nhật theo lịch sử nước đi của ván. */
    public void update(MoveHistory history) {
        List<String> lines = history.toDisplayLines();
        if (lines.equals(list.getItems())) {
            return;
        }
        list.getItems().setAll(lines);
        if (!lines.isEmpty()) {
            list.scrollTo(lines.size() - 1);
        }
    }
}
