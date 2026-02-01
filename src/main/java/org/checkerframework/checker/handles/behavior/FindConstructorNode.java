package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record FindConstructorNode(ClassNode owner, SignatureNode methodType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<SignatureType> methodTypes = methodType().evaluate(context).toList();
        if (context.failIfAnyUnknown(methodTypes)) {
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final SignatureType type : methodTypes) {
            if (type.returnType().type().getKind() != TypeKind.VOID) {
                context.error("methodhandles.findctor.return.type.void");
                return Stream.empty();
            }
            for (final ClassType classType : owners) {
                result.add(new SignatureType(type.parameterTypes(), classType));
            }
        }
        // TODO recognize varargs methods
        return result.build();
    }
}
