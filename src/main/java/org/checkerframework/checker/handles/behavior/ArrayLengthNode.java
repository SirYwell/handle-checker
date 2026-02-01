package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.ArrayConstructorNode.hasNonArrayType;

public record ArrayLengthNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        List<ClassType> classType = classNode().evaluate(context).toList();
        if (context.failIfAnyUnknown(classType)) {
            return Stream.empty();
        }
        if (hasNonArrayType(context, classType)) {
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.primitiveType(TypeKind.INT));
        return CollectionSupport.mapToStream(classType, ct -> new SignatureType(List.of(ct), intType));
    }
}
