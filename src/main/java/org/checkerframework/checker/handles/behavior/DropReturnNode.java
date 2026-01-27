package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record DropReturnNode(SignatureNode target) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final ClassType voidType = new ClassType(context.voidType());
        List<SignatureType> target = target().evaluate(context).toList();
        if (context.failIfAnyEmpty(target)) {
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(target, sig -> sig.withReturnType(voidType));
    }
}
