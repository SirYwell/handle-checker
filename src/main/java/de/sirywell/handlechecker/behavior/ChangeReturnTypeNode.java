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
