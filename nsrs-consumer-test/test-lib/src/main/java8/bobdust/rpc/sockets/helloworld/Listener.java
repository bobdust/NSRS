package bobdust.rpc.sockets.helloworld;

import java.io.IOException;

import bobdust.rpc.sockets.Responder;
import bobdust.rpc.sockets.dummies.*;
import bobdust.rpc.sockets.dummies.impl.*;
import bobdust.rpc.sockets.impl.*;

public class Listener {
	
	public static void main(String[] args) throws IOException, InterruptedException
	{
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 1234;
		Responder assistant = ResponderFactory.get(GreetingAssistantImpl.class, port);
		assistant.start();
		ResponderFactory
			.listen(port)
			.<Gratitude, GratitudeImpl>register(Gratitude.class, () -> new GratitudeImpl())
			.start();
		System.out.println("Greeting Assistant started.");
	}

}
