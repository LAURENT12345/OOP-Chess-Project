package view;

import controller.GameController;
import controller.GameSettings;
import controller.UiBridge;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Color;
import model.PieceType;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * Cửa sổ chính: chuyển giữa menu và màn hình ván cờ, hiện popup, chạy đồng hồ thời gian thực.
 * Cài đặt {@link UiBridge} để {@link GameController} (không biết JavaFX) nhờ giao diện làm việc.
 */
public class MainFrame implements UiBridge, InfoPanel.Actions {
    private static final String EXTENSION = "*.chess";

    private final Stage stage;
    private final StackPane content = new StackPane();
    private final OverlayLayer overlay = new OverlayLayer();
    private final StackPane toastLayer = new StackPane();
    private final StackPane root = new StackPane(content, toastLayer, overlay);
    private final Timeline clockTimeline = new Timeline();

    private GameController controller;
    private GameView gameView;
    private long lastTickNanos;

    public MainFrame(Stage stage) {
        this.stage = stage;
        toastLayer.setMouseTransparent(true);
        toastLayer.setAlignment(Pos.CENTER);

        clockTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(100), e -> onClockTick()));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
    }

    /** Hiện cửa sổ với màn hình menu. */
    public void show() {
        Scene scene = new Scene(root, 1120, 780);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Cờ vua – OOP Project");
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        stage.setScene(scene);
        showMenu();
        stage.show();
    }

    // ---------- Chuyển màn hình ----------

    private void showMenu() {
        clockTimeline.stop();
        overlay.hide();
        stopController();
        controller = null;
        gameView = null;
        content.getChildren().setAll(new MenuView(this::startGame, this::requestLoad));
    }

    private void stopController() {
        if (controller != null) {
            controller.stop();
        }
    }

    private void startGame(GameSettings settings) {
        stopController();
        overlay.hide();
        controller = new GameController(settings);
        controller.setUi(this);
        gameView = new GameView(controller, this);
        content.getChildren().setAll(gameView);
        controller.newGame();
        startClock();
    }

    private void startClock() {
        lastTickNanos = System.nanoTime();
        clockTimeline.playFromStart();
    }

    private void onClockTick() {
        long now = System.nanoTime();
        // Giới hạn mỗi lần trừ để máy ngủ/treo rồi mở lại không làm hết giờ oan.
        long elapsed = Math.min(500, (now - lastTickNanos) / 1_000_000);
        lastTickNanos = now;
        if (controller == null) {
            return;
        }
        controller.tick(elapsed);
        gameView.updateClocks();
    }

    // ---------- UiBridge ----------

    @Override
    public void refresh() {
        if (gameView != null) {
            gameView.update();
        }
    }

    @Override
    public void askPromotion(Color color, Consumer<PieceType> callback) {
        overlay.showPromotion(color, callback);
    }

    @Override
    public void askDrawResponse(Color responder, Consumer<Boolean> callback) {
        String who = controller.getPlayerName(responder);
        overlay.showDialog("Đề nghị hòa",
                who + " (" + responder.getDisplayName() + "), bạn có đồng ý hòa không?",
                new OverlayLayer.Choice("Đồng ý hòa", "primary", () -> callback.accept(true)),
                new OverlayLayer.Choice("Từ chối", "secondary", () -> callback.accept(false)));
    }

    @Override
    public void announce(Announcement kind, String title, String message) {
        switch (kind) {
            case CHECK:
                showToast(title);
                break;
            case GAME_OVER:
                overlay.showDialog(title, message,
                        new OverlayLayer.Choice("Ván mới", "primary", () -> controller.newGame()),
                        new OverlayLayer.Choice("Xem bàn cờ", "secondary", null));
                break;
            default:
                overlay.showDialog(title, message, new OverlayLayer.Choice("Đóng", "primary", null));
                break;
        }
    }

    @Override
    public void schedule(long delayMillis, Runnable task) {
        PauseTransition pause = new PauseTransition(Duration.millis(delayMillis));
        pause.setOnFinished(e -> task.run());
        pause.play();
    }

    /** Thông báo ngắn tự mờ dần (dùng cho "Chiếu!"). */
    private void showToast(String text) {
        Label toast = new Label(text);
        toast.getStyleClass().add("toast");
        StackPane.setAlignment(toast, Pos.CENTER);
        // Nằm giữa bàn cờ (không đè lên panel bên phải): dịch sang trái bằng nửa bề rộng panel.
        StackPane.setMargin(toast, new Insets(0, 340, 0, 0));
        toastLayer.getChildren().setAll(toast);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.millis(1100));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), toast);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> toastLayer.getChildren().remove(toast));
        new SequentialTransition(fadeIn, hold, fadeOut).play();
    }

    // ---------- InfoPanel.Actions ----------

    @Override
    public void requestNewGame() {
        confirmIfInProgress("Ván mới", "Bỏ ván hiện tại và bắt đầu ván mới?", () -> controller.newGame());
    }

    @Override
    public void requestMenu() {
        confirmIfInProgress("Về menu", "Bỏ ván hiện tại và quay về menu?", this::showMenu);
    }

    private void confirmIfInProgress(String title, String message, Runnable action) {
        boolean inProgress = controller != null && !controller.getGame().isOver()
                && !controller.getGame().getHistory().isEmpty();
        if (!inProgress) {
            action.run();
            return;
        }
        overlay.showDialog(title, message,
                new OverlayLayer.Choice("Đồng ý", "primary", action),
                new OverlayLayer.Choice("Hủy", "secondary", null));
    }

    @Override
    public void requestSave() {
        FileChooser chooser = chooser("Lưu ván cờ");
        chooser.setInitialFileName("vancho.chess");
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        if (!file.getName().contains(".")) {
            file = new File(file.getPath() + ".chess");
        }
        try {
            controller.save(file.toPath());
            announce(Announcement.INFO, "Đã lưu", "Đã lưu ván cờ vào:\n" + file.getName());
        } catch (IOException e) {
            announce(Announcement.INFO, "Không lưu được", e.getMessage());
        }
    }

    @Override
    public void requestLoad() {
        File file = chooser("Tải ván cờ").showOpenDialog(stage);
        if (file == null) {
            return;
        }
        GameController loaded = new GameController(new GameSettings());
        loaded.setUi(this);
        try {
            gameView = null; // chưa có màn hình mới: bỏ qua refresh trong lúc tải
            loaded.load(file.toPath());
        } catch (IOException e) {
            announce(Announcement.INFO, "Không tải được", e.getMessage());
            return;
        }
        stopController();
        overlay.hide();
        controller = loaded;
        gameView = new GameView(controller, this);
        content.getChildren().setAll(gameView);
        gameView.update();
        startClock();
    }

    private FileChooser chooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ván cờ (" + EXTENSION + ")", EXTENSION));
        return chooser;
    }

    /** Nút gốc của cửa sổ (dùng khi chụp ảnh màn hình để làm báo cáo / kiểm thử giao diện). */
    Node getRoot() {
        return root;
    }
}
