package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record DropReturnNode(
    BehaviorNode<SignatureType> target
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> targetResult = target().evaluate(context);
        if (!(targetResult instanceof NormalResult<SignatureType>)) {
            // both illegal and unknown
            return targetResult;
        }
        List<SignatureType> target = targetResult.toList();
        final ClassType voidType = new ClassType(context.voidType());
        return NormalResult.signature(CollectionSupport.mapToStream(target, sig -> sig.withReturnType(voidType)));
    }
}
