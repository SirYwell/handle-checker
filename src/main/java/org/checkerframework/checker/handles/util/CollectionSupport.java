package org.checkerframework.checker.handles.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.SequencedCollection;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum CollectionSupport {
    ;

    public static <T> List<T> append(List<T> list, final T t) {
        list = new ArrayList<>(list);
        list.add(t);
        return list;
    }

    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> List<T> append(List<T> list, final T... ts) {
        list = new ArrayList<>(list);
        Collections.addAll(list, ts);
        return list;
    }

    public static <T> List<T> appendAll(List<T> list, Collection<? extends T> ts) {
        list = new ArrayList<>(list);
        list.addAll(ts);
        return list;
    }

    public static <T> List<T> prepend(List<T> list, T t) {
        var result = new ArrayList<T>(list.size() + 1);
        result.add(t);
        result.addAll(list);
        return result;
    }

    public static List<String> mapToString(List<?> list) {
        return list.stream().map(Object::toString).toList();
    }

    public static <E> boolean pairwiseEqual(List<E> a, List<E> b, BiPredicate<E, E> comparison) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            E e1 = a.get(i);
            E e2 = b.get(i);
            if (!comparison.test(e1, e2)) {
                return false;
            }
        }
        return true;
    }

    public static <T> String joinToString(List<T> elements, Function<T, String> toString, String delimiter) {
        return elements.stream().map(toString).collect(Collectors.joining(delimiter));
    }

    public static <T, R> Stream<R> mapOrEmpty(Stream<T> stream, Predicate<T> predicate, Function<T, R> mapper) {
        return mapOrEmpty(stream::iterator, predicate, mapper);
    }

    public static <T, R> Stream<R> mapOrEmpty(Iterable<T> iterable, Predicate<T> predicate, Function<T, R> mapper) {
        Stream.Builder<R> result = Stream.builder();
        for (T t : iterable) {
            if (!predicate.test(t)) {
                return Stream.empty();
            }
            result.add(mapper.apply(t));
        }
        return result.build();
    }

    public static <T, R> Stream<R> mapToStream(Collection<T> coll, Function<? super T, ? extends R> map) {
        Stream.Builder<R> result = Stream.builder();
        for (T t : coll) {
            result.add(map.apply(t));
        }
        return result.build();
    }

    public static <T, R> List<R> map(List<T> list, Function<? super T, ? extends R> map) {
        List<R> result = new ArrayList<>(list.size());
        for (T t : list) {
            result.add(map.apply(t));
        }
        return result;
    }

    public static <T, U, R> Stream<R> crossProduct(
        Collection<T> ts,
        Collection<U> us,
        BiFunction<? super T, ? super U, ? extends R> fun
    ) {
        Stream.Builder<R> result = Stream.builder();
        for (T t : ts) {
            for (U u : us) {
                result.add(fun.apply(t, u));
            }
        }
        return result.build();
    }

    public static <T> Optional<T> findFirst(SequencedCollection<T> coll, Predicate<? super T> predicate) {
        for (T t : coll) {
            if (predicate.test(t)) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    public static <T> boolean any(Collection<T> coll, Predicate<? super T> predicate) {
        for (T t : coll) {
            if (predicate.test(t)) {
                return true;
            }
        }
        return false;
    }
}
