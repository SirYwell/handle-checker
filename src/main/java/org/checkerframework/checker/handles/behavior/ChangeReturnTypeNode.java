package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;

public record ChangeReturnTypeNode(List<SignatureType> signatures, ClassNode newReturnType) implements BehaviorNode {
    @Override
    public void evaluate(final EvaluationContext context) {
        final String[] list = signatures().stream().flatMap(signature -> changeReturnType(signature, context))
            .map(SignatureType::toString)
            .toArray(String[]::new);
        replaceSignature(context, list);
    }

    private Stream<SignatureType> changeReturnType(final SignatureType signature, final EvaluationContext context) {
        return newReturnType().types().stream().map(type -> new SignatureType(signature.parameterTypes(), type));
    }
}
