package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record ThrowExceptionNode(ClassNode returnType, ClassNode exType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        List<ClassType> returnType = returnType().evaluate(context).toList();
        List<ClassType> exType = exType().evaluate(context).toList();
        if (context.failIfAnyUnknown(returnType, exType)) {
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(returnType, exType, (rt, et) -> new SignatureType(List.of(et), rt));
    }
}
