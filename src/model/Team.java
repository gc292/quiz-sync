package model;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private final String id;
    private final List<Player> teamPlayers;
    private int score;
    private int lastRoundPoints;

    public Team(String id) {
        this.id = id;
        this.teamPlayers = new ArrayList<>();
        this.score = 0;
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
        teamPlayers.add(player);
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(teamPlayers);
    }

    public int getNumberOfPlayers() {
        return teamPlayers.size();
    }
}