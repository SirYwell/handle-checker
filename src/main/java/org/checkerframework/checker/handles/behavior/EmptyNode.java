package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

public record EmptyNode(SignatureNode methodType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        // no need to check for TOP methodType - each has an empty MethodHandle
        return methodType().evaluate(context);
    }
}
