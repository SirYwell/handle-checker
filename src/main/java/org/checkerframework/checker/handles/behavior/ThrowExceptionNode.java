package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;
import java.util.stream.Stream;

public record ThrowExceptionNode(ClassNode returnType, ClassNode exType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        final ClassType[] returnType = returnType().evaluate(context).toArray(ClassType[]::new);
        final ClassType[] exType = exType().evaluate(context).toArray(ClassType[]::new);
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final ClassType rt : returnType) {
            for (final ClassType et : exType) {
                result.add(new SignatureType(List.of(et), rt));
            }
        }
        return result.build();
    }
}
