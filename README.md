# README #

* Quick summary: (Non-Sucking) RPC socket library.
* Version: 1.1.0.
* Dependencies:
  * JRE 7 or 8/11/17/21/25/27
  * javassist 3.23.2-GA or 3.33.0-GA

## Usage ##

Reference to maven central package

### Maven ###

Add this dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.github.bobdust</groupId>
    <artifactId>nsrs</artifactId>
    <version>1.1.0</version>
</dependency>
```

Or run

```shell
mvn dependency:get -Dartifact=io.github.bobdust:nsrs:1.1.0

```

### Gradle (Groovy) ###

Add this to your `build.gradle`:

```groovy
implementation 'io.github.bobdust:nsrs:1.1.0'
```

### Gradle (Kotlin) ###

Add this to your `build.gradle.kts`:

```kotlin
implementation("io.github.bobdust:nsrs:1.1.0")
```

Define service contracts

```java
package bobdust.rpc.sockets.dummies;

public interface GreetingAssistant {

    String hello();
    String welcome(String name, Greeting greeting);
}

public interface Gratitude {
    GreetingResult thanks(Greeting greeting, String greetingFollowup);
}

public record Greeting(String message) implements Serializable {
    private static final long serialVersionUID = 1L;
}

public record GreetingResult(String result) implements java.io.Serializable {

}

```

Define service implementations

```java
package bobdust.rpc.sockets.dummies.impl;

import bobdust.rpc.sockets.dummies.*;

public class GreetingAssistantImpl implements GreetingAssistant {

 @Override
 public String hello() {
  return "Hello, world!";
 }

 @Override
 public String welcome(String name, Greeting greeting) {
  if (name == null || name.isEmpty()) {
   if (greeting != null) {
    return greeting.message();
   }
   throw new IllegalArgumentException("Name cannot be null or empty");
  }
  return "Welcome, " + name + "!";
 }

}

public class GratitudeImpl implements bobdust.rpc.sockets.dummies.Gratitude {

    @Override
    public GreetingResult thanks(bobdust.rpc.sockets.dummies.Greeting greeting,
            String greetingFollowup) {
        return new GreetingResult(
                "Thanks, %s. %s".formatted(greeting.message(), greetingFollowup));
    }

}
```

Run services at server-side

```java
import java.io.IOException;

import bobdust.rpc.sockets.dummies.*;
import bobdust.rpc.sockets.dummies.impl.*;
import bobdust.rpc.sockets.impl.*;

public class Listener {
 
 public static void main(String[] args) throws IOException
 {
  final int port = 1234;
  var assistant = ResponderFactory.get(GreetingAssistantImpl.class, port);
  assistant.start();
  ResponderFactory
   .listen(port)
   .<Gratitude, GratitudeImpl>register(Gratitude.class, () -> new GratitudeImpl())
   .start();
  System.out.println("Greeting Assistant started.");
  System.in.read();
 }

}
```

Call services at client-side

```java
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import bobdust.rpc.sockets.dummies.*;
import bobdust.rpc.sockets.impl.*;
import javassist.*;

public class Caller {

 public static void main(String[] args)
   throws NoSuchMethodException, IllegalArgumentException, InstantiationException, IllegalAccessException,
   InvocationTargetException, NotFoundException, CannotCompileException, IOException {
  var ip = "127.0.0.1";
  var host = "localhost";
  int port = 1234;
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

  var gratitude = RequestorFactory.connect(host, port).mount(Gratitude.class).As(Gratitude.class);
  var result = gratitude.thanks(new Greeting("dude"), "Nice day!");
  System.out.println(result);
 }

}
```

## License ##

This project is licensed under the Commercial Restricted License (CRL) v1.1.
See [LICENSE.md](LICENSE.md) for details.

For commercial use, please contact [ceillingbob@gmail.com] for licensing options.

> OOP is the bone of my framework
>
> Principle is my body and pattern is my blood
>
> I have created over a thousand codes
>
> Unknown to Book, nor known to Library
>
> Have a lot of pain troubleshooting issues
>
> Yet, those hands will never write anything
>
> So as I pray,
>
> ***unlimited open source***.
