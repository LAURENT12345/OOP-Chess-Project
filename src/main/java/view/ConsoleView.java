package view;

import controller.GameController;
import controller.GameMode;
import controller.GameSettings;
import controller.UiBridge;
import logic.Game;
import model.Color;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Position;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Giao diện dòng lệnh tối giản: in bàn cờ bằng chữ, đọc lệnh từ bàn phím.
 * Dùng chung {@link GameController} với giao diện JavaFX nên có đủ bot, đồng hồ, Undo/Redo, lưu/tải.
 * <p>
 * Không dùng JavaFX; đọc/ghi qua {@code BufferedReader}/{@code PrintStream} nên kiểm thử được bằng chuỗi.
 */
public class ConsoleView implements UiBridge {
    private static final String DEFAULT_FILE = "vancho.chess";
    private static final String HELP = String.join("\n",
            "Lệnh:",
            "  e2e4 (hoặc e2 e4)   đi quân từ e2 tới e4; phong cấp thêm chữ q/r/b/n, ví dụ e7e8q",
            "  e2                  xem các nước đi hợp lệ của quân ở e2",
            "  undo / redo         hoàn tác / làm lại",
            "  draw                đề nghị hòa",
            "  resign              đầu hàng",
            "  history             in toàn bộ các nước đã đi",
            "  new                 ván mới (cùng thiết lập)",
            "  save [file]         lưu ván (mặc định " + DEFAULT_FILE + ")",
            "  load [file]         tải ván",
            "  view                đổi kiểu hiển thị quân: ký tự cờ (nền tối) / ký tự cờ (nền sáng) / chữ cái",
            "  help                hiện bảng lệnh này",
            "  quit                thoát",
            "Kiểu chữ cái: HOA là quân Trắng (K vua, Q hậu, R xe, B tượng, N mã, P tốt), thường là quân Đen.",
            "Nếu quân cờ hiện thành ô vuông/dấu ?, gõ view cho tới khi chọn kiểu chữ cái.");

    /** Kiểu vẽ quân cờ trên terminal. */
    enum Style {
        /** Quân Trắng là ký tự đặc (sáng trên nền tối), quân Đen là ký tự rỗng. */
        DARK_TERMINAL("ký tự cờ, nền tối"),
        /** Ngược lại: quân Trắng là ký tự rỗng, quân Đen là ký tự đặc. */
        LIGHT_TERMINAL("ký tự cờ, nền sáng"),
        /** K Q R B N P (hoa = Trắng, thường = Đen), chạy được ở mọi terminal. */
        LETTERS("chữ cái");

        private final String label;

        Style(String label) {
            this.label = label;
        }

        Style next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    private static final String WHITE_OUTLINE = "\u2654\u2655\u2656\u2657\u2658\u2659"; // K Q R B N P rỗng
    private static final String BLACK_SOLID = "\u265A\u265B\u265C\u265D\u265E\u265F";    // K Q R B N P đặc
    private static final PieceType[] ORDER = {
        PieceType.KING, PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN
    };

    private final BufferedReader in;
    private final PrintStream out;
    private final Deque<Runnable> pending = new ArrayDeque<>();

    private GameController controller;
    private boolean quit;
    private Style style = Style.DARK_TERMINAL;
    /** Chữ phong cấp người chơi đã gõ kèm nước đi (q/r/b/n) để khỏi hỏi lại. */
    private PieceType typedPromotion;

    public ConsoleView(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    // ---------- Vòng lặp chính ----------

    /** Hỏi thiết lập rồi chơi cho tới khi thoát (lệnh quit hoặc hết dữ liệu nhập). */
    public void run() throws IOException {
        out.println("=== CỜ VUA (dòng lệnh) ===");
        GameSettings settings = askSettings();
        if (settings == null) {
            return;
        }
        controller = new GameController(settings);
        controller.setUi(this);
        controller.newGame();
        runPending();
        out.println("Gõ help để xem các lệnh.");

        long last = System.nanoTime();
        while (!quit) {
            printState();
            String line = prompt(promptText());
            if (line == null) {
                break;
            }
            // Thời gian suy nghĩ của người chơi được trừ vào đồng hồ.
            long now = System.nanoTime();
            controller.tick((now - last) / 1_000_000);
            handle(line.trim());
            runPending();
            last = System.nanoTime();
        }
    }

    private String prompt(String text) throws IOException {
        out.print(text);
        out.flush();
        return in.readLine();
    }

    private GameSettings askSettings() throws IOException {
        GameSettings s = new GameSettings();
        String mode = prompt("Chế độ: 1) 2 người  2) Máy ngẫu nhiên  3) Máy tham ăn  [1]: ");
        if (mode == null) {
            return null;
        }
        mode = mode.trim();
        s.setMode(mode.equals("2") ? GameMode.VS_RANDOM_BOT
                : mode.equals("3") ? GameMode.VS_GREEDY_BOT : GameMode.TWO_PLAYERS);
        if (s.getMode().isBot()) {
            String side = prompt("Bạn cầm quân (w = Trắng, b = Đen) [w]: ");
            if (side == null) {
                return null;
            }
            s.setHumanColor(side.trim().toLowerCase(Locale.ROOT).startsWith("b") ? Color.BLACK : Color.WHITE);
        }
        String minutes = prompt("Thời gian mỗi bên, tính bằng phút (0 = không giới hạn) [0]: ");
        if (minutes == null) {
            return null;
        }
        try {
            s.setTimeMillis(Math.round(Double.parseDouble(minutes.trim()) * 60_000));
        } catch (NumberFormatException e) {
            s.setTimeMillis(0);
        }
        return s;
    }

    private void runPending() {
        while (!pending.isEmpty()) {
            pending.poll().run();
        }
    }

    // ---------- Xử lý lệnh ----------

    private void handle(String raw) throws IOException {
        if (raw.isEmpty()) {
            return;
        }
        String[] words = raw.split("\\s+");
        String cmd = words[0].toLowerCase(Locale.ROOT);
        String arg = words.length > 1 ? words[1] : null;

        switch (cmd) {
            case "quit":
            case "exit":
                quit = true;
                return;
            case "help":
            case "?":
                out.println(HELP);
                return;
            case "undo":
                reportIf(!controller.canUndo(), "Không thể hoàn tác lúc này.");
                controller.undo();
                return;
            case "redo":
                reportIf(!controller.canRedo(), "Không thể làm lại lúc này.");
                controller.redo();
                return;
            case "resign":
                controller.resign();
                return;
            case "draw":
                controller.offerDraw();
                return;
            case "new":
                controller.newGame();
                return;
            case "history":
                printHistory();
                return;
            case "view":
                style = style.next();
                out.println("Kiểu hiển thị quân: " + style.label);
                return;
            case "save":
                save(arg);
                return;
            case "load":
                load(arg);
                return;
            default:
                break;
        }
        handleBoardInput(raw);
    }

    private void reportIf(boolean condition, String message) {
        if (condition) {
            out.println(message);
        }
    }

    /** Nhập kiểu "e2e4", "e2 e4", "e7e8q" hoặc chỉ "e2" (xem nước đi). */
    private void handleBoardInput(String raw) {
        String compact = raw.toLowerCase(Locale.ROOT).replaceAll("[\\s-]+", "");
        if (compact.matches("[a-h][1-8]")) {
            showMovesFrom(Position.fromAlgebraic(compact));
        } else if (compact.matches("[a-h][1-8][a-h][1-8][qrbn]?")) {
            playMove(compact);
        } else {
            out.println("Không hiểu lệnh \"" + raw + "\". Gõ help để xem các lệnh.");
        }
    }

    private void showMovesFrom(Position from) {
        Game game = controller.getGame();
        Piece piece = game.getBoard().getPiece(from);
        if (piece == null) {
            out.println("Ô " + from + " trống.");
            return;
        }
        List<Move> moves = game.getLegalMoves(from);
        if (moves.isEmpty()) {
            out.println("Quân ở " + from + " không có nước đi hợp lệ"
                    + (piece.getColor() != game.getTurn() ? " (chưa tới lượt)." : "."));
            return;
        }
        StringBuilder sb = new StringBuilder("Nước đi hợp lệ của " + from + ":");
        for (Move m : moves) {
            sb.append(' ').append(m.toCoordinate().substring(2));
        }
        out.println(sb);
    }

    private void playMove(String compact) {
        Position from = Position.fromAlgebraic(compact.substring(0, 2));
        Position to = Position.fromAlgebraic(compact.substring(2, 4));
        typedPromotion = compact.length() == 5 ? PieceType.fromSymbol(compact.charAt(4)) : null;

        int before = controller.getGame().getHistory().size();
        controller.cancelSelection();
        controller.onSquareClicked(from);
        controller.onSquareClicked(to);
        controller.cancelSelection();
        typedPromotion = null;

        if (controller.getGame().getHistory().size() == before) {
            out.println(explainIllegal(from, to));
        }
    }

    private String explainIllegal(Position from, Position to) {
        Game game = controller.getGame();
        if (game.isOver()) {
            return "Ván đã kết thúc. Gõ new để chơi ván mới.";
        }
        if (!controller.isHumanTurn()) {
            return "Chưa tới lượt bạn.";
        }
        Piece piece = game.getBoard().getPiece(from);
        if (piece == null) {
            return "Ô " + from + " không có quân.";
        }
        if (piece.getColor() != game.getTurn()) {
            return "Quân ở " + from + " không phải của " + game.getTurn().getDisplayName() + ".";
        }
        return "Nước đi " + from + "-" + to + " không hợp lệ. Gõ " + from + " để xem các nước hợp lệ.";
    }

    private void save(String arg) {
        Path file = Paths.get(arg == null ? DEFAULT_FILE : arg);
        try {
            controller.save(file);
            out.println("Đã lưu ván vào " + file.toAbsolutePath());
        } catch (IOException e) {
            out.println("Không lưu được: " + e.getMessage());
        }
    }

    private void load(String arg) {
        Path file = Paths.get(arg == null ? DEFAULT_FILE : arg);
        try {
            controller.load(file);
            out.println("Đã tải ván từ " + file.toAbsolutePath());
        } catch (IOException e) {
            out.println("Không tải được: " + e.getMessage());
        }
    }

    // ---------- In ra màn hình ----------

    private String promptText() {
        Game game = controller.getGame();
        Color turn = game.getTurn();
        String who = game.isOver() ? "hết ván" : turn.getDisplayName();
        return who + "> ";
    }

    private void printState() {
        Game game = controller.getGame();
        out.println();
        out.println(renderBoard(game, controller.isFlipped(), style));
        if (controller.getClock().isEnabled()) {
            out.println("Giờ: " + controller.getPlayerName(Color.WHITE) + " (Trắng) "
                    + controller.getClock().format(Color.WHITE) + " | "
                    + controller.getPlayerName(Color.BLACK) + " (Đen) "
                    + controller.getClock().format(Color.BLACK));
        }
        Move last = game.getLastMove();
        out.println("Nước vừa đi: " + (last == null ? "-" : last + " (" + game.getHistory().size() + " nước)"));
        out.println(controller.getStatusText());
    }

    private void printHistory() {
        List<String> lines = controller.getGame().getHistory().toDisplayLines();
        if (lines.isEmpty()) {
            out.println("Chưa có nước đi nào.");
        }
        lines.forEach(out::println);
    }

    /** Ký tự của một quân theo kiểu hiển thị. */
    static char symbol(Piece p, Style style) {
        if (style == Style.LETTERS) {
            return p.getSymbol();
        }
        int index = 0;
        while (ORDER[index] != p.getType()) {
            index++;
        }
        boolean white = p.getColor() == Color.WHITE;
        boolean solid = (style == Style.DARK_TERMINAL) == white;
        return (solid ? BLACK_SOLID : WHITE_OUTLINE).charAt(index);
    }

    /** Bàn cờ dạng chữ; lật lại khi người chơi cầm quân Đen. */
    static String renderBoard(Game game, boolean flipped, Style style) {
        StringBuilder sb = new StringBuilder();
        String files = flipped ? "h g f e d c b a" : "a b c d e f g h";
        sb.append("    ").append(files).append('\n');
        for (int i = 0; i < Position.SIZE; i++) {
            int r = flipped ? Position.SIZE - 1 - i : i;
            String rank = String.valueOf(Position.SIZE - r);
            sb.append(' ').append(rank).append("  ");
            for (int j = 0; j < Position.SIZE; j++) {
                int c = flipped ? Position.SIZE - 1 - j : j;
                Piece p = game.getBoard().getPiece(r, c);
                sb.append(p == null ? '.' : symbol(p, style));
                if (j < Position.SIZE - 1) {
                    sb.append(' ');
                }
            }
            sb.append("  ").append(rank).append('\n');
        }
        sb.append("    ").append(files);
        return sb.toString();
    }

    // ---------- UiBridge ----------

    @Override
    public void refresh() {
        // Giao diện dòng lệnh vẽ lại ở đầu mỗi vòng lặp nên không cần làm gì ở đây.
    }

    @Override
    public void askPromotion(Color color, Consumer<PieceType> callback) {
        if (typedPromotion != null) {
            callback.accept(typedPromotion);
            return;
        }
        try {
            while (true) {
                String answer = prompt("Phong cấp thành (q = hậu, r = xe, b = tượng, n = mã) [q]: ");
                if (answer == null || answer.trim().isEmpty()) {
                    callback.accept(PieceType.QUEEN);
                    return;
                }
                String a = answer.trim().toLowerCase(Locale.ROOT);
                if (a.matches("[qrbn]")) {
                    callback.accept(PieceType.fromSymbol(a.charAt(0)));
                    return;
                }
            }
        } catch (IOException e) {
            callback.accept(PieceType.QUEEN);
        }
    }

    @Override
    public void askDrawResponse(Color responder, Consumer<Boolean> callback) {
        try {
            String a = prompt(controller.getPlayerName(responder) + " (" + responder.getDisplayName()
                    + "), bạn đồng ý hòa? (y/n) [n]: ");
            callback.accept(a != null && a.trim().toLowerCase(Locale.ROOT).startsWith("y"));
        } catch (IOException e) {
            callback.accept(false);
        }
    }

    @Override
    public void announce(Announcement kind, String title, String message) {
        switch (kind) {
            case CHECK:
                out.println("*** " + title.toUpperCase(Locale.ROOT) + " " + message);
                break;
            case GAME_OVER:
                out.println("=== " + title + " " + message + " === (gõ new để chơi ván mới)");
                break;
            default:
                out.println(title + ": " + message);
                break;
        }
    }

    @Override
    public void schedule(long delayMillis, Runnable task) {
        // Không cần chờ: bot đi ngay sau lệnh của người chơi (chạy ở runPending()).
        pending.add(task);
    }
}
