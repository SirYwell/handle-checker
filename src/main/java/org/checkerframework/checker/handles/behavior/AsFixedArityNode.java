package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record AsFixedArityNode(SignatureNode signatureNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return signatureNode().evaluate(context)
            .map(signature -> {
                if (signature.variadic()) {
                    return new SignatureType(signature.parameterTypes(), signature.returnType());
                }
                return signature;
            });
    }
}
