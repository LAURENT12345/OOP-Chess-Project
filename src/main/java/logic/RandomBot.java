package logic;

import model.Move;

import java.util.List;
import java.util.Random;

/** Bot ngẫu nhiên: chọn bừa một trong các nước hợp lệ. */
public class RandomBot implements BotStrategy {
    private final Random random;

    public RandomBot() {
        this(new Random());
    }

    /** Truyền {@link Random} có seed để kiểm thử lặp lại được. */
    public RandomBot(Random random) {
        this.random = random;
    }

    @Override
    public String getName() {
        return "Bot ngẫu nhiên";
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> moves = game.getAllLegalMoves();
        return moves.isEmpty() ? null : moves.get(random.nextInt(moves.size()));
    }
}
