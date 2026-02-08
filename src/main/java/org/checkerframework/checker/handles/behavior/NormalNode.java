package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.Type;

import java.util.List;

public record NormalNode<T extends Type>(Class<T> cls, List<T> values) implements BehaviorNode<T> {

    @Override
    public EvaluationResult<T> evaluate(final EvaluationContext context) {
        return new NormalResult<>(cls, values().stream());
    }
}
