package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.ArrayConstructorNode.hasNonArrayType;
import static org.checkerframework.checker.handles.behavior.ArrayElementGetterNode.componentType;

public record ArrayElementSetterNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        List<ClassType> classTypes = classNode().evaluate(context).toList();
        if (context.failIfAnyUnknown(classTypes)) {
            return Stream.empty();
        }
        if (hasNonArrayType(context, classTypes)) {
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        ClassType voidType = new ClassType(context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID));
        return CollectionSupport.mapToStream(
            classTypes,
            ct -> new SignatureType(List.of(ct, intType, componentType(ct)), voidType)
        );
    }
}
