package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

public record ArrayConstructorNode(ClassNode classNode) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        if (classNode().evaluate(context)
                .anyMatch(ct -> ct.type().getKind() != TypeKind.ARRAY)) {
            context.checker().reportError(context.tree(), "methodhandles.arraytype");
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        List<ClassType> parameters = List.of(intType);
        return classNode().evaluate(context).map(ct -> new SignatureType(parameters, ct));
    }
}
