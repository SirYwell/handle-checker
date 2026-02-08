package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record ThrowExceptionNode(
    BehaviorNode<ClassType> returnType,
    BehaviorNode<ClassType> exType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> returnTypeResult = returnType().evaluate(context);
        EvaluationResult<ClassType> exTypeResult = exType().evaluate(context);
        if (EvaluationResult.anyIllegal(returnTypeResult, exTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(returnTypeResult, exTypeResult)) {
            // no error state
            return UnknownResult.SIGNATURE;
        }
        List<ClassType> returnType = returnTypeResult.toList();
        List<ClassType> exType = exTypeResult.toList();
        return NormalResult.signature(
            CollectionSupport.crossProduct(returnType, exType, (rt, et) -> new SignatureType(List.of(et), rt))
        );
    }
}
