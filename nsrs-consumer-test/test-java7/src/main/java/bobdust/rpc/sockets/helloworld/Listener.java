package bobdust.rpc.sockets.helloworld;

import java.io.IOException;
import bobdust.core.function.*;
import bobdust.rpc.sockets.dummies.*;
import bobdust.rpc.sockets.dummies.impl.*;
import bobdust.rpc.sockets.*;
import bobdust.rpc.sockets.impl.*;

public class Listener {
	
	public static void main(String[] args) throws IOException, InterruptedException
	{
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 1234;
		Responder assistant = ResponderFactory.get(GreetingAssistantImpl.class, port);
		assistant.start();
		ResponderFactory
			.listen(port)
			.<Gratitude, GratitudeImpl>register(Gratitude.class, new Supplier<GratitudeImpl>() {
				@Override
				public GratitudeImpl get() {
					return new GratitudeImpl();
				}
			})
			.start();
		System.out.println("Greeting Assistant started.");
	}

}
