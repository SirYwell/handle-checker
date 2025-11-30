package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.stream.Stream;

public record WithoutNameNode(LayoutNode receiver) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        return receiver().evaluate(context)
            .map(l -> l.withName(null)).distinct();
    }
}
