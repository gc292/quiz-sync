package messages;

import java.io.Serializable;

public record LoginMessage(String game, String team, String username) implements Serializable {

	private static final long serialVersionUID = 1L;


}
