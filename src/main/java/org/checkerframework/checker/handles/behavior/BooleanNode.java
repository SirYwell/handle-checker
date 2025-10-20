package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.BooleanType;


public record BooleanNode(List<BooleanType> booleans) implements BehaviorNode<BooleanType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<BooleanType> evaluate(final EvaluationContext context) {
        return booleans().stream();
    }
}
