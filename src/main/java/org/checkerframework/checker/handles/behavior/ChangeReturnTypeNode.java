package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record ChangeReturnTypeNode(SignatureNode signatureNode, ClassNode newReturnType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return signatureNode().evaluate(context)
            .flatMap(this::changeReturnType);
    }

    private Stream<SignatureType> changeReturnType(final SignatureType signature) {
        return newReturnType().types().stream().map(type -> new SignatureType(signature.parameterTypes(), type));
    }
}
