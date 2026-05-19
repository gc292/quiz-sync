package config;

public final class Constants {

    // Network

    public static final String SERVER_IP = "localhost";
    public static final int SERVER_PORT = 2424;
    public static final int MAX_RUNNING_GAMES = 5;

    // Game

    public static final int ROUND_DURATION_SECONDS = 15;
    public static final int MAX_TEAMS = 20;
    public static final int MAX_PLAYERS_PER_TEAM = 10;
    public static final int BONUS_COUNT = 2;
    public static final int BONUS_FACTOR = 2;
    public static final int GAME_CODE_LENGTH = 6;
    public static final String GAME_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    // Quiz

    public static final String QUIZ_PATH = "src/main/resources/quizzes.json";
    public static final int MAX_OPTIONS = 4;

    // GUI

    public static final int WINDOW_WIDTH = 900;
    public static final int WINDOW_HEIGHT = 300;
    public static final int SCOREBOARD_WIDTH = 220;

    private Constants() {
    }
}