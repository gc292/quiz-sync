package messages;

import java.io.Serial;
import java.io.Serializable;

public record LoginResponse(boolean accepted, String message) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}