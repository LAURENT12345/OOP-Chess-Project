import javafx.application.Application;
import javafx.stage.Stage;
import view.MainFrame;

/**
 * Điểm khởi động của game cờ vua.
 * Chạy: {@code mvn javafx:run}
 */
public class Main extends Application {
    @Override
    public void start(Stage stage) {
        new MainFrame(stage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
