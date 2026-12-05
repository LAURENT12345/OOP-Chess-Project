import view.ConsoleView;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Điểm khởi động của bản chơi trên terminal (không cần JavaFX).
 * Chạy: {@code .\play.ps1} (PowerShell) hoặc {@code java -cp target/classes ConsoleMain}.
 */
public class ConsoleMain {
    public static void main(String[] args) throws IOException {
        // Ép UTF-8 để tiếng Việt hiển thị đúng bất kể cấu hình mặc định của terminal.
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(FileDescriptor.in), StandardCharsets.UTF_8));
        new ConsoleView(in, out).run();
    }
}
