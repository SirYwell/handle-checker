package org.checkerframework.checker.handles.util;

import org.checkerframework.checker.handles.context.Context;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;
import java.util.function.Consumer;

public record Path(LList<PathElementType> taken, boolean hasDereference, LayoutType selected) {

    public static boolean apply(
        LayoutType current,
        LList<List<PathElementType>> elements,
        Consumer<Path> result,
        Context context
    ) {
        return apply(current, elements, new LList.Nil<>(), false, result, context);
    }

    private static boolean apply(
        LayoutType current,
        LList<List<PathElementType>> elements,
        LList<PathElementType> taken,
        boolean hasDereference,
        Consumer<Path> result,
        Context context
    ) {
        switch (elements) {
            case LList.Cons(var element, var tail):
                for (PathElementType e : element) {
                    switch (e) {
                        case PathElementType.DereferenceElementType.INSTANCE -> {
                            if (!(current instanceof LayoutType.AddressLayoutType alt && alt.targetLayout() != null)) {
                                context.error("layout.path.mismatch.dereference");
                                return false;
                            }
                            apply(alt.targetLayout(), tail, taken.prepend(e), true, result, context);
                        }
                        case PathElementType.OpenSequenceElementType.INSTANCE -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                context.error("layout.path.mismatch.open.sequence");
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result, context);
                        }
                        case PathElementType.IndexSequenceElementType(var index) -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                context.error("layout.path.mismatch.index.sequence");
                                return false;
                            }
                            if (st.elementCount().value() <= index.value()) {
                                context.error("layout.path.mismatch.index.sequence.out.of.bounds");
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result, context);
                        }
                        case PathElementType.RangeSequenceElementType(var start, _) -> {
                            if (!(current instanceof LayoutType.SequenceType st)) {
                                context.error("layout.path.mismatch.range.sequence");
                                return false;
                            }
                            if (st.elementCount().value() <= start.value()) {
                                context.error("layout.path.mismatch.range.sequence.out.of.bounds");
                                return false;
                            }
                            apply(st.elementType(), tail, taken.prepend(e), hasDereference, result, context);
                        }
                        case PathElementType.NameGroupElementType(var name) -> {
                            if (!(current instanceof LayoutType.GroupLayoutType glt)) {
                                context.error("layout.path.mismatch.name.group");
                                return false;
                            }
                            var first = CollectionSupport.findFirst(glt.members(), l -> l.hasName(name));
                            if (first.isEmpty()) {
                                context.error("layout.path.mismatch.name.group.missing");
                                return false;
                            }
                            apply(first.get(), tail, taken.prepend(e), hasDereference, result, context);
                        }
                        case PathElementType.IndexGroupElementType(var index) -> {
                            if (!(current instanceof LayoutType.GroupLayoutType glt)) {
                                context.error("layout.path.mismatch.index.group");
                                return false;
                            }
                            if (glt.members().size() <= index.value()) {
                                context.error("layout.path.mismatch.index.group.out.of.bounds");
                                return false;
                            }
                            LayoutType member = glt.members().get((int) index.value());
                            apply(member, tail, taken.prepend(e), hasDereference, result, context);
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
