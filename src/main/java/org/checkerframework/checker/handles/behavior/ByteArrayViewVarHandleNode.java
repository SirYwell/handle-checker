package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;

import static org.checkerframework.checker.handles.behavior.ArrayElementGetterNode.componentType;

public record ByteArrayViewVarHandleNode(BehaviorNode<ClassType> arrayType) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        ClassType byteArrayType = new ClassType(context.arrayType(context.primitiveType(TypeKind.BYTE)));
        return byteStorageView(context, arrayType(), byteArrayType);
    }

    static EvaluationResult<AccessorType> byteStorageView(
        EvaluationContext context,
        BehaviorNode<ClassType> arrayType,
        ClassType byteArrayType
    ) {
        EvaluationResult<ClassType> arrayTypeResult = arrayType.evaluate(context);
        if (EvaluationResult.anyIllegal(arrayTypeResult)) {
            return IllegalResult.ACCESSOR;
        }
        if (arrayTypeResult instanceof UnknownResult<ClassType>) {
            context.error("methodhandles.expected.numeric.arraytype");
            return IllegalResult.ACCESSOR;
        }
        List<ClassType> classType = arrayTypeResult.toList();
        if (CollectionSupport.any(classType, ct -> ct.type().getKind() != TypeKind.ARRAY || invalidArrayType(ct))) {
            context.error("methodhandles.expected.numeric.arraytype");
            return IllegalResult.ACCESSOR;
        }
        ClassType intType = new ClassType(context.primitiveType(TypeKind.INT));
        return NormalResult.accessor(
            CollectionSupport.mapToStream(
                classType,
                ct -> new AccessorType(List.of(byteArrayType, intType), componentType(ct), false)
            )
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
