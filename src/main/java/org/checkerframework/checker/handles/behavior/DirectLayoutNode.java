package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record DirectLayoutNode(List<LayoutType> layouts) implements LayoutNode {

    @Override
    public Stream<LayoutType> evaluate(final EvaluationContext context) {
        return layouts().stream();
    }
}
