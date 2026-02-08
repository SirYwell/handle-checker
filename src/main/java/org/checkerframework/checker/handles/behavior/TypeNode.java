package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record TypeNode(
    BehaviorNode<SignatureType> receiver
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        // make sure no varargs signature escapes!
        return new AsFixedArityNode(receiver()).evaluate(context);
    }
}
