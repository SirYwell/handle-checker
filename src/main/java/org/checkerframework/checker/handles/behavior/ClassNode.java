package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;

import java.util.List;
import java.util.stream.Stream;

public record ClassNode(List<ClassType> types) implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        return types().stream();
    }
}
