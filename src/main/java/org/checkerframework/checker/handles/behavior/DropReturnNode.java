package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

public record DropReturnNode(SignatureNode target) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final ClassType voidType = new ClassType(context.voidType());
        return target().evaluate(context).map(sig -> sig.withReturnType(voidType));
    }
}
