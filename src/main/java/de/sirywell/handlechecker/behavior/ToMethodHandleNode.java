package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.SignatureType;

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
