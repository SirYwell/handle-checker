package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.PathElementType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record GroupElementByNameNode(StringNode name) implements PathElementNode {
    @Override
    public Stream<PathElementType> evaluate(EvaluationContext context) {
        List<StringType> name = name().evaluate(context).toList();
        if (context.failIfAnyEmpty(name)) {
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(name, PathElementType.NameGroupElementType::new);
    }
}
