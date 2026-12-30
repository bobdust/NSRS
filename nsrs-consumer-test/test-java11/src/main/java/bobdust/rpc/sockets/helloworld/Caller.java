package bobdust.rpc.sockets.helloworld;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import bobdust.rpc.sockets.dummies.*;
import bobdust.rpc.sockets.impl.*;
import javassist.*;

public class Caller {

	public static void main(String[] args)
			throws NoSuchMethodException, IllegalArgumentException, InstantiationException, IllegalAccessException,
			InvocationTargetException, NotFoundException, CannotCompileException, IOException, InterruptedException {
		String ip = "127.0.0.1";
		String host = "localhost";
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 1234;
		GreetingAssistant assistant = RequestorFactory.get(GreetingAssistant.class, ip, port);
		String words = assistant.hello();
		System.out.println(words);
		words = assistant.welcome(null, new Greeting("Cuckoo!"));
		System.out.println(words);
		try {
			words = assistant.welcome(null, null);
		} catch (Exception e) {
			System.out.println("Expected exception: " + e.getMessage());
		}

		Gratitude gratitude = RequestorFactory.connect(host, port).mount(Gratitude.class).As(Gratitude.class);
		GreetingResult result = gratitude.thanks(new Greeting("dude"), "Nice day!");
		System.out.println(result);
	}

}
