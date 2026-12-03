package logic;

import model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Bot tham ăn: chọn nước ăn được quân có giá trị cao nhất (phong cấp cũng được cộng điểm).
 * Nếu nhiều nước bằng điểm (hoặc không có nước ăn quân) thì chọn ngẫu nhiên trong số đó.
 */
public class GreedyBot implements BotStrategy {
    private final Random random;

    public GreedyBot() {
        this(new Random());
    }

    public GreedyBot(Random random) {
        this.random = random;
    }

    @Override
    public String getName() {
        return "Bot tham ăn";
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> best = new ArrayList<>();
        int bestScore = Integer.MIN_VALUE;
        for (Move m : game.getAllLegalMoves()) {
            int score = score(m);
            if (score > bestScore) {
                bestScore = score;
                best.clear();
            }
            if (score == bestScore) {
                best.add(m);
            }
        }
        return best.isEmpty() ? null : best.get(random.nextInt(best.size()));
    }

    /** Điểm của một nước: giá trị quân ăn được + phần lời khi phong cấp (so với Tốt). */
    static int score(Move m) {
        int score = 0;
        if (m.getCaptured() != null) {
            score += m.getCaptured().getType().getValue();
        }
        if (m.isPromotion()) {
            score += m.getPromotion().getValue() - 1;
        }
        return score;
    }
}
