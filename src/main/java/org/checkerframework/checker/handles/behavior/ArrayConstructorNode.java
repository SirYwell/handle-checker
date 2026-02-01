package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record ArrayConstructorNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        List<ClassType> classType = classNode().evaluate(context).toList();
        if (context.failIfAnyUnknown(classType)) {
            return Stream.empty();
        }
        if (hasNonArrayType(context, classType)) {
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        List<ClassType> parameters = List.of(intType);
        return CollectionSupport.mapToStream(classType, ct -> new SignatureType(parameters, ct));
    }

    static boolean hasNonArrayType(EvaluationContext context, List<ClassType> classType) {
        if (CollectionSupport.any(classType, ct -> ct.type().getKind() != TypeKind.ARRAY)) {
            context.checker().reportError(context.tree(), "methodhandles.arraytype");
            return true;
        }
        return false;
    }
}
