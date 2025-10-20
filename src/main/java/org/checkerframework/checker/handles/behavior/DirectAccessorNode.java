package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;

public record DirectAccessorNode(List<AccessorType> signatures) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return signatures().stream();
    }
}
