package bobdust.rpc.sockets.dummies;

/**
 * GreetingResult
 */
public final class GreetingResult implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final String result;

    public GreetingResult(String result) {
        this.result = result;
    }

    public String result() {
        return result;
    }
}
