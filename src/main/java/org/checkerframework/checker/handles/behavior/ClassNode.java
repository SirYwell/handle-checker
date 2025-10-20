package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;

public record ClassNode(List<ClassType> types) implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {

    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        return types().stream();
    }
}
