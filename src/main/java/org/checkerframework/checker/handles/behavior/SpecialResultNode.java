package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.Type;

public record SpecialResultNode<T extends Type>(EvaluationResult<T> result) implements BehaviorNode<T> {
    @Override
    public EvaluationResult<T> evaluate(EvaluationContext context) {
        return result();
    }
}
