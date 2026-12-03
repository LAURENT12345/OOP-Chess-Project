package logic;

import model.Board;
import model.Color;
import model.Move;
import model.MoveHistory;
import model.Piece;
import model.PieceFactory;
import model.PieceType;
import model.Player;
import model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Một ván cờ: bàn cờ, lượt đi, trạng thái, lịch sử nước đi (qua Command) và kết thúc ván.
 * <p>
 * GUI / controller chỉ cần: {@link #getLegalMoves(Position)} để hiện nước hợp lệ,
 * {@link #makeMove(Position, Position, PieceType)} để đi, {@link #undo()} / {@link #redo()},
 * {@link #getStatus()} để biết chiếu / chiếu hết / hòa.
 */
public class Game {
    private final Board board;
    private final Player whitePlayer;
    private final Player blackPlayer;
    private final CommandManager commands = new CommandManager();
    private final MoveHistory history;
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();

    private Color turn;
    private GameStatus status = GameStatus.ONGOING;
    /** Kết quả "ép buộc" (đầu hàng / hết giờ / hòa thuận); null nếu ván kết thúc theo luật. */
    private GameStatus forcedResult;
    private Color forcedWinner;

    /** Ván mới với hai người chơi mặc định. */
    public Game() {
        this(new Player("Trắng", Color.WHITE), new Player("Đen", Color.BLACK));
    }

    /** Ván mới từ thế cờ ban đầu. */
    public Game(Player white, Player black) {
        this(newStartBoard(), Color.WHITE, white, black);
    }

    private Game(Board board, Color turn, Player white, Player black) {
        this.board = board;
        this.turn = turn;
        this.whitePlayer = white;
        this.blackPlayer = black;
        this.history = new MoveHistory(turn);
        refreshStatus();
    }

    private static Board newStartBoard() {
        Board b = new Board();
        b.setupInitialPosition();
        return b;
    }

    // ---------- Truy vấn ----------

    /** Bàn cờ thật. Chỉ đọc; muốn đi quân hãy dùng {@link #makeMove}. */
    public Board getBoard() {
        return board;
    }

    /** Bên đang đến lượt. */
    public Color getTurn() {
        return turn;
    }

    public Player getPlayer(Color color) {
        return color == Color.WHITE ? whitePlayer : blackPlayer;
    }

    public Player getCurrentPlayer() {
        return getPlayer(turn);
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean isOver() {
        return status.isOver();
    }

    /** Bên thắng: chiếu hết / đối thủ đầu hàng / hết giờ; null nếu hòa hoặc chưa kết thúc. */
    public Color getWinner() {
        if (status == GameStatus.CHECKMATE) {
            return turn.opposite();
        }
        if (status == GameStatus.RESIGNED || status == GameStatus.TIMEOUT) {
            return forcedWinner;
        }
        return null;
    }

    /** Bên đến lượt có đang bị chiếu không. */
    public boolean isInCheck() {
        return status == GameStatus.CHECK || status == GameStatus.CHECKMATE;
    }

    /** Vị trí Vua đang bị chiếu (để GUI đánh dấu), hoặc null nếu không bị chiếu. */
    public Position getCheckedKingPosition() {
        return isInCheck() ? board.findKing(turn) : null;
    }

    /** Nước hợp lệ của quân ở {@code from}; rỗng nếu ô trống, không phải lượt quân đó, hoặc ván đã kết thúc. */
    public List<Move> getLegalMoves(Position from) {
        Piece p = board.getPiece(from);
        if (isOver() || p == null || p.getColor() != turn) {
            return new ArrayList<>();
        }
        return Rules.getLegalMoves(board, from);
    }

    /** Mọi nước hợp lệ của bên đang đến lượt (dùng cho Bot). */
    public List<Move> getAllLegalMoves() {
        if (isOver()) {
            return new ArrayList<>();
        }
        return Rules.getAllLegalMoves(board, turn);
    }

    /** Nước đi từ {@code from} tới {@code to} có phải nước phong cấp không (để GUI hỏi chọn quân). */
    public boolean isPromotionMove(Position from, Position to) {
        for (Move m : getLegalMoves(from)) {
            if (m.getTo().equals(to) && m.isPromotion()) {
                return true;
            }
        }
        return false;
    }

    // ---------- Đi quân ----------

    /**
     * Đi quân từ {@code from} tới {@code to}. Nếu là nước phong cấp mà {@code promotion == null}
     * thì mặc định phong Hậu.
     *
     * @return true nếu nước đi hợp lệ và đã được thực hiện
     */
    public boolean makeMove(Position from, Position to, PieceType promotion) {
        for (Move m : getLegalMoves(from)) {
            if (!m.getTo().equals(to)) {
                continue;
            }
            if (!m.isPromotion() || (promotion == null ? m.getPromotion() == PieceType.QUEEN
                    : m.getPromotion() == promotion)) {
                return makeMove(m);
            }
        }
        return false;
    }

    /** Đi một nước (so khớp với danh sách nước hợp lệ bằng {@link Move#equals}). */
    public boolean makeMove(Move move) {
        List<Move> legal = getLegalMoves(move.getFrom());
        int index = legal.indexOf(move);
        if (index < 0) {
            return false;
        }
        commands.execute(new MoveCommand(this, legal.get(index)));
        return true;
    }

    /** Đi nước theo dạng "e2e4" / "e7e8q" (dùng khi tải ván từ file). */
    public boolean makeMove(String coordinate) {
        if (coordinate == null || (coordinate.length() != 4 && coordinate.length() != 5)) {
            return false;
        }
        try {
            Position from = Position.fromAlgebraic(coordinate.substring(0, 2));
            Position to = Position.fromAlgebraic(coordinate.substring(2, 4));
            PieceType promo = coordinate.length() == 5 ? PieceType.fromSymbol(coordinate.charAt(4)) : null;
            return makeMove(from, to, promo);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // ---------- Undo / Redo (Command pattern) ----------

    public boolean canUndo() {
        return forcedResult == null && commands.canUndo();
    }

    public boolean canRedo() {
        return forcedResult == null && commands.canRedo();
    }

    /** Hoàn tác nước đi gần nhất. Không dùng được sau khi ván đã kết thúc do đầu hàng / hết giờ / hòa. */
    public boolean undo() {
        return forcedResult == null && commands.undo();
    }

    /** Làm lại nước vừa hoàn tác. */
    public boolean redo() {
        return forcedResult == null && commands.redo();
    }

    /** Các nước đã đi, từ đầu ván (để hiện danh sách nước đi / lưu file). */
    public List<Move> getMoveHistory() {
        return history.asList();
    }

    /** Lịch sử nước đi dạng đối tượng (chỉ đọc), có sẵn hàm định dạng cho GUI và lưu file. */
    public MoveHistory getHistory() {
        return history;
    }

    /** Nước đi gần nhất (để highlight), hoặc null. */
    public Move getLastMove() {
        return history.getLast();
    }

    // ---------- Observer pattern ----------

    /** Đăng ký nhận thông báo mỗi khi trạng thái ván thay đổi (đi quân, Undo/Redo, kết thúc ván). */
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (GameObserver o : observers) {
            o.onGameChanged(this);
        }
    }

    // ---------- Kết thúc ván ngoài luật cờ ----------

    /** {@code loser} đầu hàng. */
    public void resign(Color loser) {
        endGame(GameStatus.RESIGNED, loser.opposite());
    }

    /** {@code loser} hết giờ. */
    public void timeout(Color loser) {
        endGame(GameStatus.TIMEOUT, loser.opposite());
    }

    /** Hai bên đồng ý hòa (sau khi một bên đề nghị và bên kia chấp nhận). */
    public void agreeDraw() {
        endGame(GameStatus.DRAW, null);
    }

    /** Kết thúc ván với kết quả ngoài luật cờ (cũng dùng khi tải ván đã kết thúc từ file). */
    void endGame(GameStatus result, Color winner) {
        if (isOver()) {
            return;
        }
        forcedResult = result;
        forcedWinner = winner;
        status = result;
        notifyObservers();
    }

    // ---------- Gọi từ MoveCommand ----------

    void onMoveApplied(Move move) {
        history.add(move);
        turn = turn.opposite();
        refreshStatus();
        notifyObservers();
    }

    void onMoveReverted() {
        history.removeLast();
        turn = turn.opposite();
        refreshStatus();
        notifyObservers();
    }

    private void refreshStatus() {
        if (forcedResult != null) {
            status = forcedResult;
            return;
        }
        boolean check = Rules.isInCheck(board, turn);
        if (!Rules.hasAnyLegalMove(board, turn)) {
            status = check ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        } else {
            status = check ? GameStatus.CHECK : GameStatus.ONGOING;
        }
    }

    // ---------- FEN (dựng thế cờ cho test, lưu/tải ván) ----------

    /**
     * Dựng ván từ chuỗi FEN, ví dụ "8/8/8/8/8/5k2/5p2/5K2 w - - 0 1".
     * Số nước đi nửa/đủ ở cuối FEN (nếu có) bị bỏ qua.
     */
    public static Game fromFen(String fen) {
        String[] parts = fen.trim().split("\\s+");
        if (parts.length < 2) {
            throw new IllegalArgumentException("FEN không hợp lệ: " + fen);
        }
        String castling = parts.length > 2 ? parts[2] : "-";
        String enPassant = parts.length > 3 ? parts[3] : "-";

        Board board = new Board();
        String[] rows = parts[0].split("/");
        if (rows.length != Position.SIZE) {
            throw new IllegalArgumentException("FEN không hợp lệ (cần 8 hàng): " + fen);
        }
        for (int r = 0; r < Position.SIZE; r++) {
            int c = 0;
            for (char ch : rows[r].toCharArray()) {
                if (Character.isDigit(ch)) {
                    c += ch - '0';
                } else {
                    if (c >= Position.SIZE) {
                        throw new IllegalArgumentException("FEN không hợp lệ (hàng quá dài): " + fen);
                    }
                    Color color = Character.isUpperCase(ch) ? Color.WHITE : Color.BLACK;
                    Piece p = PieceFactory.create(PieceType.fromSymbol(ch), color);
                    p.setMoved(movedFromFen(p, r, c, castling));
                    board.setPiece(new Position(r, c), p);
                    c++;
                }
            }
        }
        if (!enPassant.equals("-")) {
            board.setEnPassantTarget(Position.fromAlgebraic(enPassant));
        }
        Color turn = parts[1].equals("b") ? Color.BLACK : Color.WHITE;
        return new Game(board, turn, new Player("Trắng", Color.WHITE), new Player("Đen", Color.BLACK));
    }

    /** Suy ra cờ "đã di chuyển" của quân từ vị trí và quyền nhập thành trong FEN. */
    private static boolean movedFromFen(Piece p, int row, int col, String castling) {
        boolean white = p.getColor() == Color.WHITE;
        int home = white ? 7 : 0;
        switch (p.getType()) {
            case PAWN:
                return row != (white ? 6 : 1);
            case KING:
                return !(row == home && col == 4
                        && (castling.contains(white ? "K" : "k") || castling.contains(white ? "Q" : "q")));
            case ROOK:
                if (row == home && col == 7 && castling.contains(white ? "K" : "k")) {
                    return false;
                }
                if (row == home && col == 0 && castling.contains(white ? "Q" : "q")) {
                    return false;
                }
                return true;
            default:
                return false;
        }
    }

    /** Xuất thế cờ hiện tại ra chuỗi FEN (số nước nửa/đủ luôn là "0 1"). */
    public String toFen() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < Position.SIZE; r++) {
            int empty = 0;
            for (int c = 0; c < Position.SIZE; c++) {
                Piece p = board.getPiece(r, c);
                if (p == null) {
                    empty++;
                } else {
                    if (empty > 0) {
                        sb.append(empty);
                        empty = 0;
                    }
                    sb.append(p.getSymbol());
                }
            }
            if (empty > 0) {
                sb.append(empty);
            }
            if (r < Position.SIZE - 1) {
                sb.append('/');
            }
        }
        sb.append(turn == Color.WHITE ? " w " : " b ");

        String rights = castlingRights();
        sb.append(rights.isEmpty() ? "-" : rights);
        Position ep = board.getEnPassantTarget();
        sb.append(' ').append(ep == null ? "-" : ep.toAlgebraic()).append(" 0 1");
        return sb.toString();
    }

    private String castlingRights() {
        StringBuilder sb = new StringBuilder();
        if (canCastleBySetup(Color.WHITE, 7)) {
            sb.append('K');
        }
        if (canCastleBySetup(Color.WHITE, 0)) {
            sb.append('Q');
        }
        if (canCastleBySetup(Color.BLACK, 7)) {
            sb.append('k');
        }
        if (canCastleBySetup(Color.BLACK, 0)) {
            sb.append('q');
        }
        return sb.toString();
    }

    private boolean canCastleBySetup(Color color, int rookCol) {
        int home = color == Color.WHITE ? 7 : 0;
        Piece king = board.getPiece(home, 4);
        Piece rook = board.getPiece(home, rookCol);
        return king != null && king.getType() == PieceType.KING && king.getColor() == color && !king.hasMoved()
                && rook != null && rook.getType() == PieceType.ROOK && rook.getColor() == color && !rook.hasMoved();
    }
}
