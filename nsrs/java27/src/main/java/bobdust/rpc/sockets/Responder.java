package bobdust.rpc.sockets;

import java.io.IOException;
import java.util.function.Supplier;

public interface Responder {
    void start() throws InterruptedException;

    void stop() throws IOException;

    <TContract, TImplementation extends TContract> Responder register(Class<TContract> clazz,
            Supplier<TImplementation> factory);
}
