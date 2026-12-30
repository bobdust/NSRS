package bobdust.rpc.sockets.server;

import java.io.IOException;

import bobdust.rpc.sockets.helloworld.Listener;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        Listener.main(args);
        System.in.read();
    }
}