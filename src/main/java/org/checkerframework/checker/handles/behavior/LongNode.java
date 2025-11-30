package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record LongNode(List<LongType> longs) implements BehaviorNode<LongType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<LongType> evaluate(final EvaluationContext context) {
        return longs.stream();
    }
}
