package org.checkerframework.checker.handles.util;

import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;
import java.util.function.Consumer;

public record Path(LList<PathElementType> taken, boolean hasDereference, LayoutType selected) {

    public static boolean apply(
        LayoutType current,
        LList<List<PathElementType>> elements,
        Consumer<Path> result
    ) {
        return apply(current, elements, new LList.Nil<>(), false, result);
    }

    private static boolean apply(
        LayoutType current,
        LList<List<PathElementType>> elements,
        LList<PathElementType> taken,
        boolean hasDereference,
        Consumer<Path> result
    ) {
        switch (elements) {
            case LList.Cons(var element, var tail):
                for (PathElementType e : element) {
                    switch (e) {
                        case PathElementType.DereferenceElementType.INSTANCE -> {
                            if (!(current instanceof LayoutType.AddressLayoutType alt && alt.targetLayout() != null)) {
                                return false;
                            }
                            apply(alt.targetLayout(), tail, taken.prepend(e), true, result);
                        }
                        case PathElementType.OpenSequenceElementType.INSTANCE -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result);
                        }
                        case PathElementType.IndexSequenceElementType(var index) -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                return false;
                            }
                            if (st.elementCount().value() <= index.value()) {
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result);
                        }
                        case PathElementType.RangeSequenceElementType(var start, _) -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                return false;
                            }
                            if (st.elementCount().value() <= start.value()) {
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result);
                        }
                        case PathElementType.NameGroupElementType(var name) -> {
                            if (!(current instanceof LayoutType.GroupLayoutType glt)) {
                                return false;
                            }
                            var first = CollectionSupport.findFirst(glt.members(), l -> l.hasName(name));
                            if (first.isEmpty()) {
                                return false;
                            }
                            apply(first.get(), tail, taken.prepend(e), hasDereference, result);
                        }
                        case PathElementType.IndexGroupElementType(var index) -> {
                            if (!(current instanceof LayoutType.GroupLayoutType glt)) {
                                return false;
                            }
                            if (glt.members().size() <= index.value()) {
                                return false;
                            }
                            apply(glt.members().get((int) index.value()), tail, taken.prepend(e), hasDereference, result);
                        }
                    }
                }
                break;
            case LList.Nil():
                result.accept(new Path(taken, hasDereference, current));
                break;
        }
        return true;
    }
}
