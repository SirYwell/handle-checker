package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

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
