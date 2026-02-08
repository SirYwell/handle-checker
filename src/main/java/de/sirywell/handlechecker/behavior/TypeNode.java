package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.SignatureType;

public record TypeNode(
    BehaviorNode<SignatureType> receiver
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        // make sure no varargs signature escapes!
        return new AsFixedArityNode(receiver()).evaluate(context);
    }
}
