import java.util.ArrayList;
import java.util.List;

public class Team {
    private String id;
    private List<Player> players;
    private int score;
    private int lastRoundPoints;

    public Team(String id) {
        this.id = id;
        this.players = new ArrayList<>();
        this.lastRoundPoints = 0;
    }

    public String getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public int getLastRoundPoints() {
        return lastRoundPoints;
    }

    public void resetLastRoundPoints() {
        this.lastRoundPoints = 0;
    }

    public void addLastRoundPoints(int points) {
        this.lastRoundPoints += points;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public List<Player> getPlayers() {
        return players;
    }
}