package messages;

import java.io.Serializable;

public class LoginMessage implements Serializable {
	
	private static final long serialVersionUID = 1L;

	private final String game;
	private final String team;
	private final String username;
	
	public LoginMessage(String game, String team, String username) {
		this.game = game;
		this.team = team;
		this.username = username;
	}
		
	public String getGame() {
		return game;
	}
	
	public String getTeam() {
		return team;
	}
	
	public String getUsername() {
		return username;
	}

}
