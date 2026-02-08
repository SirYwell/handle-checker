package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.Type;

public record SpecialResultNode<T extends Type>(EvaluationResult<T> result) implements BehaviorNode<T> {
    @Override
    public EvaluationResult<T> evaluate(EvaluationContext context) {
        return result();
    }
}
