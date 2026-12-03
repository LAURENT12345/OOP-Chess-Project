package controller;

import logic.BotStrategy;
import logic.Game;
import logic.GameClock;
import logic.GameObserver;
import logic.GameStatus;
import logic.GameStorage;
import logic.Rules;
import model.Color;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Player;
import model.Position;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Cầu nối giữa giao diện và engine: bắt click chuột (chọn quân, hiện nước hợp lệ, click ô đích để đi),
 * điều khiển đồng hồ, bot, các nút chức năng và lưu/tải ván.
 * <p>
 * Lớp này không dùng JavaFX; mọi thứ cần giao diện (popup, hẹn giờ...) đi qua {@link UiBridge}.
 * Nó cũng là {@link GameObserver} của {@link Game}: khi ván đổi, nó báo giao diện vẽ lại.
 */
public class GameController implements GameObserver {
    /** Bot "suy nghĩ" một chút để người chơi kịp nhìn nước đi. */
    private static final long BOT_DELAY_MILLIS = 600;

    private final GameSettings settings;
    private final Random random;
    private UiBridge ui = new NoUi();

    private Game game;
    private GameClock clock;
    private BotStrategy bot;

    private Position selected;
    private List<Move> selectedMoves = new ArrayList<>();

    /** Đang chờ người chơi trả lời popup (phong cấp / đề nghị hòa): chặn click và dừng đồng hồ. */
    private boolean waitingForUser;
    private boolean botPending;
    private boolean gameOverAnnounced;
    /** Tăng mỗi khi bắt đầu/tải ván để bỏ qua các việc đã hẹn của ván cũ. */
    private int generation;

    public GameController(GameSettings settings) {
        this(settings, new Random());
    }

    public GameController(GameSettings settings, Random random) {
        this.settings = settings;
        this.random = random;
    }

    /** Gắn giao diện. Gọi trước {@link #newGame()}. */
    public void setUi(UiBridge ui) {
        this.ui = ui;
    }

    // ---------- Truy vấn cho giao diện ----------

    public Game getGame() {
        return game;
    }

    public GameSettings getSettings() {
        return settings;
    }

    public GameClock getClock() {
        return clock;
    }

    public Position getSelected() {
        return selected;
    }

    /** Các nước hợp lệ của quân đang chọn (rỗng nếu chưa chọn). */
    public List<Move> getSelectedMoves() {
        return selectedMoves;
    }

    /** Bàn cờ nên lật lại để người chơi luôn ở phía dưới (khi đấu máy và cầm quân Đen). */
    public boolean isFlipped() {
        return settings.getMode().isBot() && settings.getHumanColor() == Color.BLACK;
    }

    /** Đến lượt người (không phải máy) đi. */
    public boolean isHumanTurn() {
        return !settings.getMode().isBot() || game.getTurn() == settings.getHumanColor();
    }

    public String getPlayerName(Color color) {
        return game.getPlayer(color).getName();
    }

    /** Dòng trạng thái tiếng Việt cho panel thông tin. */
    public String getStatusText() {
        Color turn = game.getTurn();
        switch (game.getStatus()) {
            case CHECK:
                return describe(turn) + " đang bị chiếu!";
            case CHECKMATE:
                return "Chiếu hết! " + winnerText();
            case STALEMATE:
                return "Hòa: hết nước đi mà không bị chiếu (stalemate)";
            case DRAW:
                return "Hòa do hai bên đồng ý";
            case RESIGNED:
                return getPlayerName(game.getWinner().opposite()) + " đã đầu hàng. " + winnerText();
            case TIMEOUT:
                return getPlayerName(game.getWinner().opposite()) + " hết giờ. " + winnerText();
            default:
                return "Lượt của " + describe(turn);
        }
    }

    private String winnerText() {
        return describe(game.getWinner()) + " thắng!";
    }

    /** Tên người chơi kèm màu quân, bỏ phần màu nếu tên đã chính là màu (ví dụ "Trắng"). */
    private String describe(Color color) {
        String name = getPlayerName(color);
        return name.equals(color.getDisplayName()) ? name : name + " (" + color.getDisplayName() + ")";
    }

    /** Ngừng điều khiển ván này (khi giao diện chuyển sang ván/màn hình khác): bỏ các việc đã hẹn. */
    public void stop() {
        generation++;
        if (game != null) {
            game.removeObserver(this);
        }
    }

    // ---------- Bắt đầu / tải ván ----------

    /** Bắt đầu ván mới theo {@link GameSettings} hiện tại. */
    public void newGame() {
        bot = settings.getMode().createBot(random);
        String white = settings.getWhiteName();
        String black = settings.getBlackName();
        if (bot != null) {
            if (settings.getHumanColor() == Color.WHITE) {
                black = bot.getName();
            } else {
                white = bot.getName();
            }
        }
        Game g = new Game(new Player(white, Color.WHITE), new Player(black, Color.BLACK));
        install(g, new GameClock(g, settings.getTimeMillis()));
    }

    private void install(Game newGame, GameClock newClock) {
        generation++;
        game = newGame;
        clock = newClock;
        game.addObserver(this);
        clearSelection();
        waitingForUser = false;
        botPending = false;
        gameOverAnnounced = game.isOver();
        ui.refresh();
        scheduleBotIfNeeded();
    }

    // ---------- Click chuột ----------

    /** Người chơi click vào một ô: chọn quân, đổi quân chọn, hoặc đi tới ô đích. */
    public void onSquareClicked(Position pos) {
        if (game.isOver() || waitingForUser || botPending || !isHumanTurn()) {
            return;
        }
        if (selected != null && hasMoveTo(pos)) {
            performHumanMove(selected, pos);
            return;
        }
        Piece piece = game.getBoard().getPiece(pos);
        if (piece != null && piece.getColor() == game.getTurn() && !pos.equals(selected)) {
            selected = pos;
            selectedMoves = game.getLegalMoves(pos);
        } else {
            clearSelection();
        }
        ui.refresh();
    }

    private boolean hasMoveTo(Position pos) {
        for (Move m : selectedMoves) {
            if (m.getTo().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    private void performHumanMove(Position from, Position to) {
        if (!game.isPromotionMove(from, to)) {
            applyHumanMove(from, to, null);
            return;
        }
        waitingForUser = true;
        int gen = generation;
        Consumer<PieceType> callback = choice -> {
            if (gen != generation) {
                return;
            }
            waitingForUser = false;
            if (choice == null) { // người chơi đóng popup: hủy nước đi
                ui.refresh();
            } else {
                applyHumanMove(from, to, choice);
            }
        };
        ui.askPromotion(game.getTurn(), callback);
    }

    private void applyHumanMove(Position from, Position to, PieceType promotion) {
        clearSelection();
        if (game.makeMove(from, to, promotion)) {
            afterMove();
        }
        ui.refresh();
    }

    /** Bỏ chọn quân đang chọn (giao diện dòng lệnh gọi trước mỗi lệnh đi quân). */
    public void cancelSelection() {
        clearSelection();
    }

    private void clearSelection() {
        selected = null;
        selectedMoves = new ArrayList<>();
    }

    /** Sau mỗi nước đi (người hoặc máy): báo chiếu / kết thúc ván, rồi tới lượt máy nếu cần. */
    private void afterMove() {
        if (game.isOver()) {
            announceGameOver();
            return;
        }
        if (game.getStatus() == GameStatus.CHECK) {
            Color turn = game.getTurn();
            ui.announce(UiBridge.Announcement.CHECK, "Chiếu!", describe(turn) + " đang bị chiếu.");
        }
        scheduleBotIfNeeded();
    }

    private void announceGameOver() {
        if (gameOverAnnounced) {
            return;
        }
        gameOverAnnounced = true;
        String title;
        String message = getStatusText();
        switch (game.getStatus()) {
            case CHECKMATE:
                title = "Chiếu hết!";
                message = winnerText();
                break;
            case STALEMATE:
            case DRAW:
                title = "Hòa!";
                break;
            case RESIGNED:
                title = "Đầu hàng";
                break;
            default:
                title = "Hết giờ";
                break;
        }
        ui.announce(UiBridge.Announcement.GAME_OVER, title, message);
    }

    // ---------- Bot ----------

    private void scheduleBotIfNeeded() {
        if (bot == null || botPending || game.isOver() || game.getTurn() == settings.getHumanColor()) {
            return;
        }
        botPending = true;
        int gen = generation;
        ui.schedule(BOT_DELAY_MILLIS, () -> {
            if (gen != generation) {
                return;
            }
            botPending = false;
            if (game.isOver() || game.getTurn() == settings.getHumanColor()) {
                return;
            }
            Move move = bot.chooseMove(game);
            if (move != null && game.makeMove(move)) {
                afterMove();
            }
            ui.refresh();
        });
    }

    // ---------- Nút chức năng ----------

    /** Người đang chơi đầu hàng (khi đấu máy: luôn là người). */
    public void resign() {
        if (game.isOver() || waitingForUser) {
            return;
        }
        Color loser = settings.getMode().isBot() ? settings.getHumanColor() : game.getTurn();
        game.resign(loser);
        clearSelection();
        announceGameOver();
        ui.refresh();
    }

    /** Đề nghị hòa. Đấu máy: máy chấp nhận nếu không hơn quân. 2 người: hỏi người kia qua popup. */
    public void offerDraw() {
        if (game.isOver() || waitingForUser || botPending) {
            return;
        }
        if (settings.getMode().isBot()) {
            Color human = settings.getHumanColor();
            boolean accepted = Rules.material(game.getBoard(), human.opposite())
                    <= Rules.material(game.getBoard(), human);
            if (accepted) {
                acceptDraw();
            } else {
                ui.announce(UiBridge.Announcement.INFO, "Đề nghị hòa", bot.getName() + " từ chối hòa.");
            }
            return;
        }
        Color responder = game.getTurn().opposite();
        waitingForUser = true;
        int gen = generation;
        ui.askDrawResponse(responder, accepted -> {
            if (gen != generation) {
                return;
            }
            waitingForUser = false;
            if (accepted) {
                acceptDraw();
            } else {
                ui.announce(UiBridge.Announcement.INFO, "Đề nghị hòa", "Đề nghị hòa bị từ chối.");
            }
        });
    }

    private void acceptDraw() {
        game.agreeDraw();
        clearSelection();
        announceGameOver();
        ui.refresh();
    }

    public boolean canUndo() {
        return game.canUndo() && !botPending && !waitingForUser;
    }

    public boolean canRedo() {
        return game.canRedo() && !botPending && !waitingForUser;
    }

    /** Hoàn tác (Command pattern). Đấu máy: lùi tới khi lại đến lượt người. */
    public void undo() {
        if (!canUndo()) {
            return;
        }
        game.undo();
        if (settings.getMode().isBot()) {
            while (game.getTurn() != settings.getHumanColor() && game.canUndo()) {
                game.undo();
            }
        }
        clearSelection();
        gameOverAnnounced = game.isOver();
        ui.refresh();
        scheduleBotIfNeeded();
    }

    /** Làm lại nước vừa hoàn tác. Đấu máy: làm lại cả nước của máy để lại đến lượt người. */
    public void redo() {
        if (!canRedo()) {
            return;
        }
        game.redo();
        if (settings.getMode().isBot() && game.getTurn() != settings.getHumanColor() && game.canRedo()) {
            game.redo();
        }
        clearSelection();
        gameOverAnnounced = game.isOver();
        ui.refresh();
        scheduleBotIfNeeded();
    }

    // ---------- Đồng hồ ----------

    /**
     * Gọi định kỳ từ giao diện với thời gian đã trôi qua.
     *
     * @return true nếu có người vừa hết giờ (ván kết thúc)
     */
    public boolean tick(long elapsedMillis) {
        if (waitingForUser) {
            return false; // popup đang mở: dừng đồng hồ
        }
        if (clock.tick(elapsedMillis) == null) {
            return false;
        }
        clearSelection();
        announceGameOver();
        ui.refresh();
        return true;
    }

    // ---------- Lưu / tải ----------

    /** Lưu ván hiện tại (kèm chế độ chơi và giờ) ra file. */
    public void save(Path file) throws IOException {
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("mode", settings.getMode().name());
        meta.put("humanColor", settings.getHumanColor().name());
        meta.put("clock", String.valueOf(clock.getInitialMillis()));
        GameStorage.save(game, meta, file);
    }

    /** Tải ván từ file và tiếp tục chơi. Ném {@link IOException} nếu file hỏng (ván hiện tại giữ nguyên). */
    public void load(Path file) throws IOException {
        GameStorage.Loaded loaded = GameStorage.load(file);
        Map<String, String> meta = loaded.getMeta();
        GameMode mode;
        Color human;
        long initial;
        try {
            mode = GameMode.valueOf(meta.getOrDefault("mode", GameMode.TWO_PLAYERS.name()));
            human = Color.valueOf(meta.getOrDefault("humanColor", Color.WHITE.name()));
            initial = Long.parseLong(meta.getOrDefault("clock", "0"));
        } catch (IllegalArgumentException e) {
            throw new IOException("Thông tin chế độ chơi trong file không hợp lệ.");
        }
        Game g = loaded.getGame();
        settings.setMode(mode);
        settings.setHumanColor(human);
        settings.setTimeMillis(initial);
        if (mode.isBot()) {
            settings.setWhiteName(human == Color.WHITE ? g.getPlayer(Color.WHITE).getName() : null);
            settings.setBlackName(human == Color.BLACK ? g.getPlayer(Color.BLACK).getName() : null);
        } else {
            settings.setWhiteName(g.getPlayer(Color.WHITE).getName());
            settings.setBlackName(g.getPlayer(Color.BLACK).getName());
        }
        bot = mode.createBot(random);
        install(g, new GameClock(g, initial, false));
    }

    /** Giao diện rỗng, dùng trước khi {@link #setUi} được gọi. */
    private static final class NoUi implements UiBridge {
        @Override
        public void refresh() {
        }

        @Override
        public void askPromotion(Color color, Consumer<PieceType> callback) {
            callback.accept(PieceType.QUEEN);
        }

        @Override
        public void askDrawResponse(Color responder, Consumer<Boolean> callback) {
            callback.accept(false);
        }

        @Override
        public void announce(Announcement kind, String title, String message) {
        }

        @Override
        public void schedule(long delayMillis, Runnable task) {
        }
    }

    // ---------- Observer ----------

    /** {@link Game} báo ván đã đổi (đi quân, Undo/Redo, kết thúc): báo giao diện vẽ lại. */
    @Override
    public void onGameChanged(Game changed) {
        if (changed == game) {
            ui.refresh();
        }
    }
}
