package bobdust.rpc.sockets.dummies;

import java.io.Serializable;

/**
 * Greeting
 */
public final class Greeting implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String message;

    public Greeting(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
