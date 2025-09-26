package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.SignatureType;

public record EmptyNode(SignatureNode methodType) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return methodType().evaluate(context);
    }
}
