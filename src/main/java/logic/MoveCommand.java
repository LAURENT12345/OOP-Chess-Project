package logic;

import model.Board;
import model.Move;
import model.Position;

/**
 * Command pattern: một nước đi có thể thực hiện và hoàn tác.
 * <p>
 * Lưu đủ thông tin để Undo chính xác: quân bị ăn (nằm trong {@link Move}), trạng thái
 * "đã di chuyển" của quân đi và ô bắt tốt qua đường trước nước đi.
 */
public class MoveCommand implements Command {
    private final Game game;
    private final Move move;

    private boolean movedBefore;
    private Position previousEnPassant;

    public MoveCommand(Game game, Move move) {
        this.game = game;
        this.move = move;
    }

    public Move getMove() {
        return move;
    }

    @Override
    public void execute() {
        Board board = game.getBoard();
        movedBefore = move.getPiece().hasMoved();
        previousEnPassant = board.getEnPassantTarget();
        board.applyMove(move);
        game.onMoveApplied(move);
    }

    @Override
    public void undo() {
        game.getBoard().undoMove(move, movedBefore, previousEnPassant);
        game.onMoveReverted();
    }
}
