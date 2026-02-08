package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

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
