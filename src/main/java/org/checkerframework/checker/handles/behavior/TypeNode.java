package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

public record TypeNode(SignatureNode receiver) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        // make sure no varargs signature escapes!
        return new AsFixedArityNode(receiver()).evaluate(context);
    }
}
