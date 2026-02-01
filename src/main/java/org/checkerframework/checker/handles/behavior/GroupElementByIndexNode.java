package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.stream.Stream;

public record GroupElementByIndexNode(LongNode index) implements PathElementNode {
    @Override
    public Stream<PathElementType> evaluate(EvaluationContext context) {
        if (context.failIfAnyUnknown(index().longs())) {
            return Stream.empty();
        }
        return CollectionSupport.mapOrEmpty(
            index().evaluate(context),
            l -> {
                if (l.value() < 0) {
                    context.error("layout.group.index.negative");
                    return false;
                }
                return true;
            },
            PathElementType.IndexGroupElementType::new
        );
    }
}
