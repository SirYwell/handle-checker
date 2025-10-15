package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.StringType;

public record FindConstructorNode(ClassNode owner, SignatureNode methodType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<SignatureType> methodTypes = methodType().evaluate(context).toList();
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
