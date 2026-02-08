package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.lang.invoke.VarHandle;
import java.util.List;

public record ToMethodHandleNode(
    BehaviorNode<AccessorType> receiver,
    List<VarHandle.AccessMode> accessModes
) implements BehaviorNode<SignatureType> {
    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        return new AccessModeTypeNode(receiver(), accessModes(), false).evaluate(context);
    }
}
