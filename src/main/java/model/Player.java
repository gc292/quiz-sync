package model;

public record Player(String user, Team team) {

    @Override
    public String toString() {
        return user;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Player player)) {
            return false;
        }

        return user.equals(player.user);
    }

    @Override
    public int hashCode() {
        return user.hashCode();
    }
}