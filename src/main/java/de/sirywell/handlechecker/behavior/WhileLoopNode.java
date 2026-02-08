package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.SignatureType;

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
