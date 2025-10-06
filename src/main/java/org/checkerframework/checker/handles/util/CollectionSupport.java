package org.checkerframework.checker.handles.util;

import java.util.ArrayList;
import java.util.List;

public enum CollectionSupport {
    ;

    public static <T> List<T> append(List<T> list, T t) {
        list = new ArrayList<>(list);
        list.add(t);
        return list;
    }
}
