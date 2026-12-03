package logic;

import model.Color;
import model.Player;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lưu / tải ván cờ ra file text, mỗi dòng dạng {@code khóa=giá trị}:
 * <pre>
 * OOP-CHESS-SAVE 1
 * white=Nhân
 * black=Trình
 * timeWhite=285000
 * timeBlack=300000
 * result=RESIGNED:BLACK        (chỉ có khi ván kết thúc ngoài luật cờ)
 * moves=e2e4 e7e5 g1f3
 * mode=VS_GREEDY_BOT           (các khóa khác do controller tự thêm vào "meta")
 * </pre>
 * Ván được dựng lại bằng cách đi lại từng nước từ đầu, nên file hỏng hoặc có nước sai sẽ bị phát hiện.
 */
public final class GameStorage {
    private static final String HEADER = "OOP-CHESS-SAVE 1";

    private GameStorage() {
    }

    /** Kết quả tải: ván cờ và các thông tin phụ (chế độ chơi, giờ ban đầu...). */
    public static final class Loaded {
        private final Game game;
        private final Map<String, String> meta;

        Loaded(Game game, Map<String, String> meta) {
            this.game = game;
            this.meta = meta;
        }

        public Game getGame() {
            return game;
        }

        /** Các cặp khóa=giá trị ngoài phần của ván (do người gọi {@code save} truyền vào). */
        public Map<String, String> getMeta() {
            return meta;
        }
    }

    /** Ghi ván ra file. {@code meta} là thông tin phụ của người gọi (có thể null). */
    public static void save(Game game, Map<String, String> meta, Path file) throws IOException {
        Files.write(file, toLines(game, meta), StandardCharsets.UTF_8);
    }

    /** Nội dung file lưu, từng dòng (tách riêng để dễ kiểm thử). */
    static List<String> toLines(Game game, Map<String, String> meta) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add("white=" + clean(game.getPlayer(Color.WHITE).getName()));
        lines.add("black=" + clean(game.getPlayer(Color.BLACK).getName()));
        lines.add("timeWhite=" + game.getPlayer(Color.WHITE).getTimeLeftMillis());
        lines.add("timeBlack=" + game.getPlayer(Color.BLACK).getTimeLeftMillis());
        GameStatus status = game.getStatus();
        if (status == GameStatus.RESIGNED || status == GameStatus.TIMEOUT || status == GameStatus.DRAW) {
            Color winner = game.getWinner();
            lines.add("result=" + status + ":" + (winner == null ? "NONE" : winner.name()));
        }
        lines.add("moves=" + game.getHistory().toCoordinateString());
        if (meta != null) {
            for (Map.Entry<String, String> e : meta.entrySet()) {
                lines.add(clean(e.getKey()) + "=" + clean(e.getValue()));
            }
        }
        return lines;
    }

    /** Đọc ván từ file. Ném {@link IOException} nếu file hỏng hoặc có nước đi không hợp lệ. */
    public static Loaded load(Path file) throws IOException {
        return fromLines(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    static Loaded fromLines(List<String> lines) throws IOException {
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            throw new IOException("Không phải file ván cờ hợp lệ (thiếu dòng \"" + HEADER + "\").");
        }
        Map<String, String> values = new LinkedHashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            int eq = line.indexOf('=');
            if (eq > 0) {
                values.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
        }

        Player white = new Player(values.getOrDefault("white", "Trắng"), Color.WHITE);
        Player black = new Player(values.getOrDefault("black", "Đen"), Color.BLACK);
        Game game = new Game(white, black);

        String moves = values.getOrDefault("moves", "");
        if (!moves.isEmpty()) {
            for (String m : moves.split("\\s+")) {
                if (!game.makeMove(m)) {
                    throw new IOException("Nước đi không hợp lệ trong file: " + m);
                }
            }
        }

        white.setTimeLeftMillis(parseLong(values.get("timeWhite")));
        black.setTimeLeftMillis(parseLong(values.get("timeBlack")));
        restoreResult(game, values.get("result"));

        Map<String, String> meta = new LinkedHashMap<>(values);
        for (String key : new String[] {"white", "black", "timeWhite", "timeBlack", "result", "moves"}) {
            meta.remove(key);
        }
        return new Loaded(game, meta);
    }

    private static void restoreResult(Game game, String result) throws IOException {
        if (result == null || result.isEmpty()) {
            return;
        }
        String[] parts = result.split(":");
        try {
            GameStatus status = GameStatus.valueOf(parts[0]);
            Color winner = parts.length > 1 && !parts[1].equals("NONE") ? Color.valueOf(parts[1]) : null;
            if (status != GameStatus.RESIGNED && status != GameStatus.TIMEOUT && status != GameStatus.DRAW) {
                throw new IllegalArgumentException(parts[0]);
            }
            game.endGame(status, winner);
        } catch (IllegalArgumentException e) {
            throw new IOException("Kết quả ván không hợp lệ trong file: " + result);
        }
    }

    private static long parseLong(String s) throws IOException {
        if (s == null || s.isEmpty()) {
            return 0;
        }
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IOException("Giá trị thời gian không hợp lệ trong file: " + s);
        }
    }

    /** Bỏ xuống dòng để mỗi cặp khóa=giá trị luôn nằm trên đúng một dòng. */
    private static String clean(String s) {
        return s == null ? "" : s.replace('\n', ' ').replace('\r', ' ');
    }
}
