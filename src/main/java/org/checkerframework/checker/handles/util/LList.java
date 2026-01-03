package org.checkerframework.checker.handles.util;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/// Immutable linked list aka Stack
public sealed interface LList<E> extends Iterable<E> {

    Stream<E> stream();

    default LList<E> prepend(E e) {
        return new Cons<>(e, this);
    }

    record Nil<E>() implements LList<E> {
        @Override
        public Stream<E> stream() {
            return Stream.empty();
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }
    }

    record Cons<E>(E element, LList<E> tail) implements LList<E> {
        @Override
        public Stream<E> stream() {
            return Stream.iterate(this, Objects::nonNull, l -> {
                    if (l.tail instanceof LList.Cons<E> t) {
                        return t;
                    }
                    return null;
                })
                .map(Cons::element);
        }

        @Override
        public Iterator<E> iterator() {
            return stream().iterator();
        }
    }

    static <E> LList<E> of(List<E> list) {
        LList<E> r = new Nil<>();
        for (E e : list.reversed()) {
            r = new Cons<>(e, r);
        }
        return r;
    }
}
