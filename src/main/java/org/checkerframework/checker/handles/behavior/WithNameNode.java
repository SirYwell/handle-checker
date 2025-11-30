package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.stream.Stream;

public record WithNameNode(LayoutNode receiver, StringNode name) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        return receiver().evaluate(context)
            .flatMap(l -> name().evaluate(context).map(l::withName));
    }
}
