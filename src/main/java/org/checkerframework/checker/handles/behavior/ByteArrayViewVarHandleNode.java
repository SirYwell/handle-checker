package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

public record ByteArrayViewVarHandleNode(ClassNode classNode) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        ClassType byteArrayType = new ClassType(types.getArrayType(types.getPrimitiveType(TypeKind.BYTE)));
        return byteStorageView(context, types, classNode(), byteArrayType);
    }

    static Stream<AccessorType> byteStorageView(final EvaluationContext context, final Types types,
                                                        final ClassNode classNode, final ClassType byteArrayType) {
        if (classNode.evaluate(context)
            .anyMatch(ct -> ct.type().getKind() != TypeKind.ARRAY || invalidArrayType(ct))) {
            context.checker().reportError(context.tree(), "methodhandles.numeric.arraytype");
            return Stream.empty();
        }
        ClassType intType = new ClassType(types.getPrimitiveType(TypeKind.INT));
        return classNode.evaluate(context)
            .map(ct -> new AccessorType(List.of(byteArrayType, intType), componentType(ct), false));
    }

    private static boolean invalidArrayType(final ClassType ct) {
        final ClassType classType = componentType(ct);
        return switch (classType.type().getKind()) {
            case SHORT, CHAR, INT, LONG, FLOAT, DOUBLE -> false;
            default -> true;
        };
    }

    private static ClassType componentType(final ClassType clazz) {
        return new ClassType(((ArrayType) clazz.type()).getComponentType());
    }
}
