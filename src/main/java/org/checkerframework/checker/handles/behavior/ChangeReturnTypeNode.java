package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;

public record ChangeReturnTypeNode(SignatureNode signatureNode, ClassNode newReturnType) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {
        final String[] list = signatureNode().signatures().stream()
            .flatMap(this::changeReturnType)
            .map(SignatureType::toString)
            .toArray(String[]::new);
        replaceSignature(context, list);
    }

    private Stream<SignatureType> changeReturnType(final SignatureType signature) {
        return newReturnType().types().stream().map(type -> new SignatureType(signature.parameterTypes(), type));
    }
}
