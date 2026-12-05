package view;

import controller.GameMode;
import controller.GameSettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Color;

import java.util.function.Consumer;

/** Màn hình menu: chọn chế độ chơi, tên người chơi, màu quân, thời gian rồi bắt đầu hoặc tải ván. */
public class MenuView extends StackPane {
    /** Một lựa chọn thời gian mỗi bên. */
    private static final class TimeOption {
        private final String label;
        private final long millis;

        TimeOption(String label, long millis) {
            this.label = label;
            this.millis = millis;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final ToggleGroup colorGroup = new ToggleGroup();
    private final TextField whiteName = new TextField();
    private final TextField blackName = new TextField();
    private final ComboBox<TimeOption> time = new ComboBox<>();
    private final VBox colorBox = new VBox(6);
    private final Label whiteLabel = new Label("Người chơi Trắng");
    private final Label blackLabel = new Label("Người chơi Đen");

    public MenuView(Consumer<GameSettings> onStart, Runnable onLoad) {
        getStyleClass().add("menu-view");

        Label title = new Label("CỜ VUA");
        title.getStyleClass().add("menu-title");
        Label pieces = new Label("♔ ♛ ♖ ♝ ♞ ♙");
        pieces.getStyleClass().add("menu-pieces");
        pieces.setFont(Theme.pieceFont(34));
        Label subtitle = new Label("Đồ án OOP · Java & JavaFX");
        subtitle.getStyleClass().add("menu-subtitle");

        VBox modes = new VBox(8);
        // Menu chỉ có 2 chế độ; VS_RANDOM_BOT vẫn giữ trong code (test, file lưu cũ).
        for (GameMode m : new GameMode[] {GameMode.TWO_PLAYERS, GameMode.VS_GREEDY_BOT}) {
            ToggleButton b = new ToggleButton(m.getDisplayName());
            b.setUserData(m);
            b.setToggleGroup(modeGroup);
            b.setMaxWidth(Double.MAX_VALUE);
            b.getStyleClass().add("choice");
            modes.getChildren().add(b);
            if (m == GameMode.TWO_PLAYERS) {
                b.setSelected(true);
            }
        }
        modeGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                old.setSelected(true); // luôn phải chọn một chế độ
            } else {
                updateVisibility();
            }
        });

        HBox colors = new HBox(8);
        for (Color c : Color.values()) {
            ToggleButton b = new ToggleButton("Cầm quân " + c.getDisplayName());
            b.setUserData(c);
            b.setToggleGroup(colorGroup);
            b.getStyleClass().add("choice");
            b.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(b, Priority.ALWAYS);
            colors.getChildren().add(b);
            if (c == Color.WHITE) {
                b.setSelected(true);
            }
        }
        colorGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                old.setSelected(true);
            }
        });
        colorBox.getChildren().addAll(sectionLabel("Bạn cầm quân"), colors);

        whiteName.setPromptText("Trắng");
        blackName.setPromptText("Đen");

        time.getItems().addAll(
                new TimeOption("Không giới hạn", 0),
                new TimeOption("3 phút", 3 * 60_000L),
                new TimeOption("5 phút", 5 * 60_000L),
                new TimeOption("10 phút", 10 * 60_000L),
                new TimeOption("15 phút", 15 * 60_000L),
                new TimeOption("30 phút", 30 * 60_000L));
        time.getSelectionModel().select(0);
        time.setMaxWidth(Double.MAX_VALUE);

        Button start = new Button("Bắt đầu ván đấu");
        start.getStyleClass().add("primary");
        start.setMaxWidth(Double.MAX_VALUE);
        start.setOnAction(e -> onStart.accept(buildSettings()));
        Button load = new Button("Tải ván đã lưu");
        load.setMaxWidth(Double.MAX_VALUE);
        load.setOnAction(e -> onLoad.run());

        VBox card = new VBox(14,
                title, pieces, subtitle,
                sectionLabel("Chế độ chơi"), modes,
                colorBox,
                whiteLabel, whiteName,
                blackLabel, blackName,
                sectionLabel("Thời gian mỗi bên"), time,
                start, load);
        card.getStyleClass().add("menu-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(28, 36, 28, 36));
        card.setMaxSize(440, VBox.USE_PREF_SIZE);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        pieces.setMaxWidth(Double.MAX_VALUE);
        pieces.setAlignment(Pos.CENTER);
        subtitle.setMaxWidth(Double.MAX_VALUE);
        subtitle.setAlignment(Pos.CENTER);

        getChildren().add(card);
        updateVisibility();
    }

    private static Label sectionLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    private GameMode selectedMode() {
        Toggle t = modeGroup.getSelectedToggle();
        return t == null ? GameMode.TWO_PLAYERS : (GameMode) t.getUserData();
    }

    private Color selectedColor() {
        Toggle t = colorGroup.getSelectedToggle();
        return t == null ? Color.WHITE : (Color) t.getUserData();
    }

    /** Khi chơi với máy: chỉ hỏi tên người, ẩn ô tên còn lại và hiện lựa chọn màu quân. */
    private void updateVisibility() {
        boolean bot = selectedMode().isBot();
        colorBox.setVisible(bot);
        colorBox.setManaged(bot);
        if (bot) {
            whiteLabel.setText("Tên của bạn");
            whiteLabel.setVisible(true);
            whiteLabel.setManaged(true);
            whiteName.setVisible(true);
            whiteName.setManaged(true);
            blackLabel.setVisible(false);
            blackLabel.setManaged(false);
            blackName.setVisible(false);
            blackName.setManaged(false);
        } else {
            whiteLabel.setText("Người chơi Trắng");
            blackLabel.setVisible(true);
            blackLabel.setManaged(true);
            blackName.setVisible(true);
            blackName.setManaged(true);
        }
    }

    private GameSettings buildSettings() {
        GameSettings s = new GameSettings();
        s.setMode(selectedMode());
        s.setHumanColor(selectedColor());
        if (selectedMode().isBot()) {
            // Ô "Tên của bạn" áp cho bên người chơi chọn.
            if (selectedColor() == Color.WHITE) {
                s.setWhiteName(whiteName.getText());
            } else {
                s.setBlackName(whiteName.getText());
            }
        } else {
            s.setWhiteName(whiteName.getText());
            s.setBlackName(blackName.getText());
        }
        s.setTimeMillis(time.getValue().millis);
        return s;
    }
}
