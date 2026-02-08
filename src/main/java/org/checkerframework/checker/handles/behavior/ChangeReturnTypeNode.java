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

public record ChangeReturnTypeNode(
    BehaviorNode<SignatureType> signatureNode,
    BehaviorNode<ClassType> newReturnType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = signatureNode().evaluate(context);
        EvaluationResult<ClassType> newReturnTypeResult = newReturnType().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, newReturnTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult || newReturnTypeResult instanceof UnknownResult) {
            // we're fine with any input, but that also means any output
            return UnknownResult.SIGNATURE;
        }
        // only normal results remaining now
        List<SignatureType> receiver = receiverResult.toList();
        List<ClassType> newReturnType = newReturnTypeResult.toList();
        return NormalResult.signature(
            CollectionSupport.crossProduct(
                receiver,
                newReturnType,
                (sig, type) -> new SignatureType(sig.parameterTypes(), type)
            )
        );
    }
}
