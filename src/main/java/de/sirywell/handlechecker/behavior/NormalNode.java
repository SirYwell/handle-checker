package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.Type;

import java.util.List;

public record NormalNode<T extends Type>(Class<T> cls, List<T> values) implements BehaviorNode<T> {

    @Override
    public EvaluationResult<T> evaluate(final EvaluationContext context) {
        return new NormalResult<>(cls, values().stream());
    }
}
