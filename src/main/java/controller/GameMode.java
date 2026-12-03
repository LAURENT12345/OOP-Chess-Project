package controller;

import logic.BotStrategy;
import logic.GreedyBot;
import logic.RandomBot;

import java.util.Random;

/** Chế độ chơi; chế độ chơi với máy kèm theo chiến lược bot (Strategy pattern). */
public enum GameMode {
    TWO_PLAYERS("2 người chơi"),
    VS_RANDOM_BOT("Chơi với máy (ngẫu nhiên)"),
    VS_GREEDY_BOT("Chơi với máy (tham ăn)");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isBot() {
        return this != TWO_PLAYERS;
    }

    /** Tạo bot tương ứng, hoặc null nếu là chế độ 2 người. */
    public BotStrategy createBot(Random random) {
        switch (this) {
            case VS_RANDOM_BOT:
                return new RandomBot(random);
            case VS_GREEDY_BOT:
                return new GreedyBot(random);
            default:
                return null;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
