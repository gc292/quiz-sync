package config;

public final class Constants {

    public static final String SERVER_IP = "localhost";

    // Network
    public static final int SERVER_PORT = 2424;
    public static final int ROUND_DURATION_SECONDS = 15;

    // Game configuration
    public static final int MAX_TEAMS = 20;
    public static final int MAX_PLAYERS_PER_TEAM = 10;
    public static final int GAME_CODE_LENGTH = 6;
    public static final String GAME_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    public static final String QUIZ_PATH = "lib/data/quizzes.json";

    // Quiz
    public static final int MAX_OPTIONS = 4;
    public static final int WINDOW_WIDTH = 900;

    // Window dimensions
    public static final int WINDOW_HEIGHT = 300;
    public static final int SCOREBOARD_WIDTH = 220;

    private Constants() {
    }
}