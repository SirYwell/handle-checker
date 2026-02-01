package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.ArrayElementGetterNode.componentType;

public record ByteArrayViewVarHandleNode(ClassNode classNode) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        ClassType byteArrayType = new ClassType(context.arrayType(context.primitiveType(TypeKind.BYTE)));
        return byteStorageView(context, classNode(), byteArrayType);
    }

    static Stream<AccessorType> byteStorageView(final EvaluationContext context,
                                                final ClassNode classNode, final ClassType byteArrayType) {
        List<ClassType> classType = classNode.evaluate(context).toList();
        if (context.failIfAnyUnknown(classType)) {
            return Stream.empty();
        }
        if (CollectionSupport.any(classType, ct -> ct.type().getKind() != TypeKind.ARRAY || invalidArrayType(ct))) {
            context.checker().reportError(context.tree(), "methodhandles.numeric.arraytype");
            return Stream.empty();
        }
        ClassType intType = new ClassType(context.primitiveType(TypeKind.INT));
        return CollectionSupport.mapToStream(
            classType,
            ct -> new AccessorType(List.of(byteArrayType, intType), componentType(ct), false)
        );
    }

    private static boolean invalidArrayType(final ClassType ct) {
        final ClassType classType = componentType(ct);
        return switch (classType.type().getKind()) {
            case SHORT, CHAR, INT, LONG, FLOAT, DOUBLE -> false;
            default -> true;
        };
    }
}
