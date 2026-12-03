package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeType;

/** Thẻ người chơi: chấm màu quân, tên và đồng hồ. Sáng lên khi đến lượt người đó. */
public class PlayerCard extends HBox {
    private final Circle dot = new Circle(8);
    private final Label name = new Label();
    private final Label clock = new Label();

    public PlayerCard() {
        getStyleClass().add("player-card");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);
        setPadding(new Insets(10, 14, 10, 14));
        dot.setStroke(Color.web("#888888"));
        dot.setStrokeWidth(1.5);
        dot.setStrokeType(StrokeType.INSIDE);
        name.getStyleClass().add("player-name");
        clock.getStyleClass().add("clock");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(dot, name, spacer, clock);
    }

    public void setPlayer(String playerName, boolean white) {
        name.setText(playerName);
        dot.setFill(white ? Color.WHITE : Color.web("#1E1E1E"));
    }

    public void setClock(String text, boolean low) {
        clock.setText(text);
        clock.getStyleClass().remove("low");
        if (low) {
            clock.getStyleClass().add("low");
        }
    }

    public void setActive(boolean active) {
        getStyleClass().remove("active");
        if (active) {
            getStyleClass().add("active");
        }
    }
}
