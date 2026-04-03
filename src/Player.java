public class Player {

    private String user;
    private Team team;

    public Player(String user, Team team) {
        this.user = user;
        this.team = team;
    }

    public String getUser() {
        return user;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    public String toString() {
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player)) return false;
        Player player = (Player) o;
        return user != null && user.equals(player.user);
    }

    @Override
    public int hashCode() {
        return user != null ? user.hashCode() : 0;
    }
}