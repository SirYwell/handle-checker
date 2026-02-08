package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record WhileLoopNode(
    BehaviorNode<SignatureType> init,
    BehaviorNode<SignatureType> body,
    BehaviorNode<SignatureType> pred
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        // the typing rules are the same, reuse!
        return new DoWhileLoopNode(init(), body(), pred()).evaluate(context);
    }
}
