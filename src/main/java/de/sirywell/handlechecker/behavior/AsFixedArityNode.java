package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record AsFixedArityNode(BehaviorNode<SignatureType> receiver) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> result = receiver().evaluate(context);
        if (!(result instanceof NormalResult<SignatureType>)) {
            // no error state upcoming here
            return result;
        }
        List<SignatureType> receiver = result.toList();
        return NormalResult.signature(
            CollectionSupport.mapToStream(
                receiver,
                signature -> {
                    if (signature.variadic()) {
                        return new SignatureType(signature.parameterTypes(), signature.returnType());
                    }
                    return signature;
                }
            )
        );
    }
}
