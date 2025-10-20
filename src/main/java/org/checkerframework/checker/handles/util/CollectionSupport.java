package org.checkerframework.checker.handles.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    public static List<String> mapToString(List<?> list) {
        return list.stream().map(Object::toString).toList();
    }
}
