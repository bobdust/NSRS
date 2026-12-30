package bobdust.core.function;

public interface Function<T, R> {
    R apply(T input);
}
