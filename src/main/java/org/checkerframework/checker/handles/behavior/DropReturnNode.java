package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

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
