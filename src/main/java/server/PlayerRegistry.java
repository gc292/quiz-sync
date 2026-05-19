package server;

import model.Player;
import model.Team;

import java.util.ArrayList;
import java.util.List;

public class PlayerRegistry {

    private final List<Player> players = new ArrayList<>();
    private final List<Team> teams = new ArrayList<>();
    private final int maxTeams;
    private final int playersPerTeam;

    public PlayerRegistry(int maxTeams, int playersPerTeam) {

        this.maxTeams = maxTeams;
        this.playersPerTeam = playersPerTeam;
    }

    // Players

    public synchronized boolean addPlayer(String username, String teamId) {

        if (isFull()) {
            return false;
        }

        Team team = findTeam(teamId);

        if (team == null) {

            if (teams.size() >= maxTeams) {
                return false;
            }

            team = new Team(teamId);
            teams.add(team);
        }

        if (team.getNumberOfPlayers() >= playersPerTeam) {
            return false;
        }

        Player player = new Player(username, team);
        players.add(player);
        team.addPlayer(player);

        return true;
    }

    public synchronized Player getPlayer(String user) {

        for (Player player : players) {

            if (player.user().equals(user)) {
                return player;
            }
        }

        return null;
    }

    public synchronized List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public synchronized List<Team> getTeams() {
        return new ArrayList<>(teams);
    }

    // Teams

    private Team findTeam(String teamId) {

        for (Team team : teams) {

            if (team.getId().equals(teamId)) {
                return team;
            }
        }

        return null;
    }

    // State

    public synchronized boolean isFull() {
        return players.size() >= maxTeams * playersPerTeam;
    }
}