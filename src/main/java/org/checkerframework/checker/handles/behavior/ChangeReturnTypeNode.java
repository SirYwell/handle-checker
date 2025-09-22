package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;

public record ChangeReturnTypeNode(SignatureNode signatureNode, ClassNode newReturnType) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final String[] list = evaluate(context)
            .map(SignatureType::toString)
            .toArray(String[]::new);
        replaceSignature(context, list);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return signatureNode().signatures().stream()
            .flatMap(this::changeReturnType);
    }

    private Stream<SignatureType> changeReturnType(final SignatureType signature) {
        return newReturnType().types().stream().map(type -> new SignatureType(signature.parameterTypes(), type));
    }
}
