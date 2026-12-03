package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import model.PieceType;

import java.util.function.Consumer;

/**
 * Lớp popup phủ lên toàn cửa sổ: hộp thoại chiếu hết / hòa / thắng / thông tin,
 * hộp chọn quân khi phong cấp và hộp xác nhận. Nền mờ chặn mọi thao tác bên dưới.
 */
public class OverlayLayer extends StackPane {
    /** Một nút trong hộp thoại. */
    public static final class Choice {
        private final String label;
        private final String styleClass;
        private final Runnable action;

        public Choice(String label, String styleClass, Runnable action) {
            this.label = label;
            this.styleClass = styleClass;
            this.action = action;
        }
    }

    public OverlayLayer() {
        getStyleClass().add("overlay");
        setVisible(false);
    }

    public boolean isShowing() {
        return isVisible();
    }

    /** Đóng popup đang mở (nếu có). */
    public void hide() {
        setVisible(false);
        getChildren().clear();
    }

    /** Hiện hộp thoại với tiêu đề, nội dung và các nút. Bấm nút sẽ đóng hộp rồi chạy hành động. */
    public void showDialog(String title, String message, Choice... choices) {
        showCard(title, message, null, choices);
    }

    /** Hộp chọn quân phong cấp. {@code callback} nhận null nếu người chơi bấm Hủy. */
    public void showPromotion(model.Color color, Consumer<PieceType> callback) {
        HBox pieces = new HBox(12);
        pieces.setAlignment(Pos.CENTER);
        PieceType[] options = {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
        for (PieceType type : options) {
            Button b = new Button(Theme.glyph(type));
            b.getStyleClass().add("promo-button");
            b.setFont(Theme.pieceFont(52));
            boolean white = color == model.Color.WHITE;
            b.setTextFill(white ? Color.WHITE : Color.web("#1E1E1E"));
            if (white) {
                b.setEffect(new DropShadow(2, 0, 0, Color.web("#222222")));
            }
            b.setOnAction(e -> {
                hide();
                callback.accept(type);
            });
            pieces.getChildren().add(b);
        }
        showCard("Phong cấp", "Chọn quân để " + color.getDisplayName() + " phong cấp:", pieces,
                new Choice("Hủy nước đi", "secondary", () -> callback.accept(null)));
    }

    private void showCard(String title, String message, Node extra, Choice... choices) {
        VBox card = new VBox(14);
        card.getStyleClass().add("dialog-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(26, 34, 24, 34));
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-title");
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("dialog-message");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(380);
        messageLabel.setTextAlignment(TextAlignment.CENTER);
        card.getChildren().addAll(titleLabel, messageLabel);
        if (extra != null) {
            card.getChildren().add(extra);
        }

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        for (Choice c : choices) {
            Button b = new Button(c.label);
            if (c.styleClass != null) {
                b.getStyleClass().add(c.styleClass);
            }
            b.setOnAction(e -> {
                hide();
                if (c.action != null) {
                    c.action.run();
                }
            });
            buttons.getChildren().add(b);
        }
        card.getChildren().add(buttons);

        getChildren().setAll(card);
        setVisible(true);
    }
}
