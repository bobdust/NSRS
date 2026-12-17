package bobdust.rpc.sockets.impl;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.*;
import java.net.UnknownHostException;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import bobdust.core.function.*;

import bobdust.rpc.sockets.*;
import javassist.*;

public class RequestorFactory {
	private static final ConcurrentHashMap<Map.Entry<AddressName, Integer>, RequestorFactory> instances = new ConcurrentHashMap<>();

	public static <T> T get(Class<T> clazz, String host, int port) throws UnknownHostException, IOException, InterruptedException {
		RequestorFactory instance = getInstance(host, port);
		return instance.connectChannel(host, port).mount(clazz).As(clazz);
	}

	public static Channel connect(String host, int port) throws UnknownHostException, IOException, InterruptedException {
		RequestorFactory instance = getInstance(host, port);
		return instance.connectChannel(host, port);
	}

	private static RequestorFactory getInstance(String host, int port) {
		Entry<AddressName, Integer> key = new AbstractMap.SimpleImmutableEntry<>(new AddressName(host), port);
		RequestorFactory instance;
		synchronized (instances) {
			if (instances.containsKey(key)) {
				instance = instances.get(key);
			} else {
				instance = new RequestorFactory();
				instances.put(key, instance);
			}
		}
		return instance;
	}

	private final ConcurrentHashMap<Map.Entry<AddressName, Integer>, Channel> channels;

	private RequestorFactory() {
		channels = new ConcurrentHashMap<>();
	}

	private Channel connectChannel(String host, int port) throws UnknownHostException, IOException, InterruptedException {
		instances.put(new AbstractMap.SimpleImmutableEntry<>(new AddressName(host), port), this);
		return buildChannel(host, port).connect();
	}

	private Channel buildChannel(String host, int port) {
		Entry<AddressName, Integer> key = new AbstractMap.SimpleImmutableEntry<>(new AddressName(host), port);
		Channel channel = null;
		synchronized (channels) {
			if (channels.containsKey(key)) {
				Channel existingChannel = channels.get(key);
				if (existingChannel instanceof ChannelImpl) {
					@SuppressWarnings("resource")
					ChannelImpl channelImpl = (ChannelImpl) existingChannel;
					if (!channelImpl.isClosed()) {
						channels.remove(key);
					} else {
						channel = channels.get(key);
					}
				} else {
					channel = channels.get(key);
				}

			}
		}
		if (channel != null) {
			return channel;
		}
		channel = new ChannelImpl(host, port, new BiFunction<Class<?>, Function<Command, CommandResult>, Object>() {
			@Override
			public Object apply(Class<?> clazz, Function<Command, CommandResult> send) {
				try {
					return buildRequestor(clazz, send);
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			}
		});
		channels.put(key, channel);
		return channel;
	}

	private Object buildRequestor(Class<?> clazz, Function<Command, CommandResult> send)
			throws NotFoundException, CannotCompileException, InstantiationException,
			IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, IOException {
		ClassPool pool = ClassPool.getDefault();
		String superClassName = Requestor.class.getName();
		CtClass ctClass = pool.makeClass(String.format("%s_%s", superClassName, clazz.getSimpleName()));
		CtClass superClass = pool.get(Requestor.class.getName());
		CtClass interfaceClass = pool.get(clazz.getName());
		ctClass.setSuperclass(superClass);
		ctClass.setInterfaces(new CtClass[] { interfaceClass });

		CtConstructor constructor = CtNewConstructor.make(
				new CtClass[] { pool.get(Function.class.getName()) },
				new CtClass[] {},
				ctClass);
		ctClass.addConstructor(constructor);

		for (Method m : clazz.getMethods()) {
			List<CtClass> parameterTypes = new ArrayList<CtClass>();
			Class<?>[] paramTypes = m.getParameterTypes();
			for (Class<?> c : paramTypes) {
				parameterTypes.add(pool.get(c.getName()));
			}
			CtClass[] types = new CtClass[parameterTypes.size()];
			parameterTypes.toArray(types);
			String methodName = m.getName();
			CtMethod methodContract = interfaceClass.getDeclaredMethod(methodName, types);
			CtClass returnType = methodContract.getReturnType();
			String body = parameterTypes.size() > 0 ? "super.invoke($args, \"%s\", \"%s\", new String[]{%s}, new String[]{%s});" : "super.invoke($args, \"%s\", \"%s\", new String[0], new String[0]);";
			ArrayList<String> paramNames = new ArrayList<>();
			for (int i = 0; i < parameterTypes.size(); i++) {
				paramNames.add(String.format("\"param%d\"", i));
			}
			String delimiter = ", ";
			StringBuilder sbNames = new StringBuilder();
			for (int i = 0; i < paramNames.size(); i++) {
				sbNames.append(paramNames.get(i));
				if (i < paramNames.size() - 1) {
					sbNames.append(delimiter);
				}
			}
			ArrayList<String> pTypes = new ArrayList<>();
			for (Class<?> c : paramTypes) {
				pTypes.add(String.format("\"%s\"", c.getName()));
			}
			StringBuilder sbTypes = new StringBuilder();
			for (int i = 0; i < pTypes.size(); i++) {
				sbTypes.append(pTypes.get(i));
				if (i < pTypes.size() - 1) {
					sbTypes.append(delimiter);
				}
			}
			body = String.format(body,
					clazz.getName(),
					methodName,
					sbNames.toString(),
					sbTypes.toString());
			if (!returnType.equals(CtClass.voidType)) {
				body = String.format("return ($r)%s", body);
			}
			body = String.format("{ %s }", body);
			CtMethod method = CtNewMethod.make(
					returnType,
					methodContract.getName(),
					types,
					methodContract.getExceptionTypes(),
					body,
					ctClass);
			ctClass.addMethod(method);
		}

		// ctClass.writeFile();
		Class<?> proxyClass = ctClass.toClass();

		Object instance = proxyClass.getConstructor(new Class[] { Function.class }).newInstance(send);
		return instance;
	}

}
