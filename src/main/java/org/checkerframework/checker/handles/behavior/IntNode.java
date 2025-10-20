package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.IntType;

public record IntNode(List<IntType> ints) implements BehaviorNode<IntType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<IntType> evaluate(final EvaluationContext context) {
        return ints.stream();
    }
}
