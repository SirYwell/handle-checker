package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.stream.Stream;

public record GroupElementByNameNode(StringNode name) implements PathElementNode {
    @Override
    public Stream<PathElementType> evaluate(EvaluationContext context) {
        return name().evaluate(context).map(PathElementType.NameGroupElementType::new);
    }
}
