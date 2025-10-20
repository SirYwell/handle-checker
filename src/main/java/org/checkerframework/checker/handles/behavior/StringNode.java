package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.StringType;

public record StringNode(List<StringType> types) implements BehaviorNode<StringType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public Stream<StringType> evaluate(final EvaluationContext context) {
        return types().stream();
    }
}
