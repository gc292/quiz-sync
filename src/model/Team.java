package model;

import java.util.ArrayList;
import java.util.List;

public class Team {

    private final String id;
    private final List<Player> players;

    private int totalPoints;
    private int roundPoints;

    public Team(String id) {
        this.id = id;
        this.players = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public int getRoundPoints() {
        return roundPoints;
    }

    public void awardPoints(int points) {
        this.roundPoints = points;
        this.totalPoints += points;
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public int getNumberOfPlayers() {
        return players.size();
    }
}