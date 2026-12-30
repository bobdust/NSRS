package bobdust.rpc.sockets.client;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import bobdust.rpc.sockets.helloworld.Caller;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException, NoSuchMethodException, IllegalArgumentException, InstantiationException, IllegalAccessException, InvocationTargetException, javassist.NotFoundException, javassist.CannotCompileException {
        Caller.main(args);
    }
}