package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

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
