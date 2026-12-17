package bobdust.rpc.sockets;

import java.io.Serializable;

public final class Parameter implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final Object value;
    private final String type;

    public Parameter(String name, Object value, String type) {
        this.name = name;
        this.value = value;
        this.type = type;
    }

    public String name() {
        return name;
    }

    public Object value() {
        return value;
    }

    public String type() {
        return type;
    }
}
