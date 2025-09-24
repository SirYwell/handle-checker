package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeKind;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record ArrayElementSetterNode(ClassNode classNode) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        if (classNode().evaluate(context)
            .anyMatch(ct -> ct.type().getKind() != TypeKind.ARRAY)) {
            context.checker().reportError(context.tree(), "methodhandles.arraytype");
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        ClassType voidType = new ClassType(context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID));
        return classNode().evaluate(context)
            .map(ct -> new SignatureType(List.of(ct, intType, componentType(ct)), voidType));
    }

    private ClassType componentType(final ClassType clazz) {
        return new ClassType(((ArrayType) clazz.type()).getComponentType());
    }
}
