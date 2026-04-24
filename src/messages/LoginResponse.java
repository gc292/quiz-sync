package messages;

import java.io.Serializable;

public record LoginResponse(boolean accepted, String message) implements Serializable {

    private static final long serialVersionUID = 1L;

}