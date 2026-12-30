package bobdust.rpc.sockets.impl;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.*;

import bobdust.rpc.sockets.*;
import javassist.*;

public class ResponderFactory {
	private static final ConcurrentHashMap<Integer, ResponderFactory> instances = new ConcurrentHashMap<Integer, ResponderFactory>();

	private static ResponderFactory getInstance(int port) {
		int key = port;
		ResponderFactory instance;
		synchronized (instances) {
			if (instances.containsKey(key)) {
				instance = instances.get(key);
			} else {
				instance = new ResponderFactory();
				instances.put(key, instance);
			}
		}
		if (instance != null) {
			return instance;
		}
		throw new IllegalStateException("Failed to create responder factory for port " + port);
	}

	public static <T> Responder get(final Class<T> clazz, int port) throws IOException {
		ResponderFactory instance = getInstance(port);
		Responder responder = instance.get(port, clazz);
		return responder;
	}

	public static Responder listen(int port) {
		final ResponderFactory instance = getInstance(port);
		Responder responder = instance.get(port, new IntFunction<Responder>() {
			@Override
			public Responder apply(int p) {
				try {
					return instance.buildResponder(p);
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			}
		});
		return responder;
	}

	private final ConcurrentHashMap<Integer, Object> objects;

	private ResponderFactory() {
		objects = new ConcurrentHashMap<Integer, Object>();
	}

	@SuppressWarnings("unchecked")
	public <T> SingleResponder<T> get(int port, final Class<T> clazz) throws IOException {
		instances.put(port, this);
		return (SingleResponder<T>) get(port, new IntFunction<Responder>() {
			@Override
			public Responder apply(final int p) {
				try {
					return buildResponder(p, clazz, new Supplier<T>() {
						@Override
						public T get() {
							try {
								return clazz.getDeclaredConstructor().newInstance();
							} catch (Exception e) {
								throw new RuntimeException(e);
							}
						}
					});
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			}
		});
	}

	private Responder get(int port, IntFunction<Responder> buildResponder) {
		int key = port;
		Responder responder;
		synchronized (objects) {
			if (objects.containsKey(key)) {
				responder = (Responder) objects.get(key);
			} else {
				responder = buildResponder.apply(port);
				if (responder == null) {
					throw new IllegalStateException("Failed to create responder for port " + port);
				}
				objects.put(key, responder);
			}
		}
		if (responder != null) {
			return responder;
		}
		throw new IllegalStateException("Failed to create responder for port " + port);
	}

	private Responder buildResponder(int port) throws NotFoundException, CannotCompileException, InstantiationException,
			IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException {
		Class<?> proxyClass = extend(ResponderImpl.class, String.format("%d", port));
		Responder responder = (Responder) proxyClass.getDeclaredConstructor(int.class).newInstance(port);
		return responder;
	}

	private <T> SingleResponder<T> buildResponder(int port, Class<T> clazz, Supplier<T> factory)
			throws IOException,
			NotFoundException,
			CannotCompileException,
			InstantiationException,
			IllegalAccessException,
			IllegalArgumentException,
			InvocationTargetException,
			NoSuchMethodException {
		Class<?> proxyClass = extend(SingleResponderImpl.class, clazz.getSimpleName());

		@SuppressWarnings("unchecked")
		SingleResponder<T> instance = (SingleResponder<T>) proxyClass.getDeclaredConstructor(int.class, Class.class, Supplier.class)
				.newInstance(port, clazz, factory);

		return instance;
	}

	private <TBase, T> Class<?> extend(Class<TBase> baseClass, String derivedSuffix)
			throws NotFoundException, CannotCompileException {
		ClassPool pool = ClassPool.getDefault();
		String superClassName = baseClass.getName();
		CtClass ctClass = pool.makeClass(String.format("%s_%s", superClassName, derivedSuffix));
		CtClass superClass = pool.get(superClassName);
		ctClass.setSuperclass(superClass);
		CtConstructor constructor = CtNewConstructor.make(
				new CtClass[] { CtClass.intType, pool.get(Class.class.getName()), pool.get(Supplier.class.getName()) },
				new CtClass[] { pool.get(IOException.class.getName()) },
				ctClass);
		ctClass.addConstructor(constructor);
		Class<?> proxyClass = ctClass.toClass(MethodHandles.lookup());
		return proxyClass;
	}
}
