package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeKind;
import java.util.List;

import static org.checkerframework.checker.handles.behavior.ArrayConstructorNode.hasNonArrayType;

public record ArrayElementGetterNode(BehaviorNode<ClassType> arrayClass) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> arrayClassResult = arrayClass().evaluate(context);
        List<ClassType> classTypes;
        switch (arrayClassResult) {
            case IllegalResult<ClassType> _ -> {
                return IllegalResult.SIGNATURE;
            }
            case NormalResult<ClassType> v -> {
                List<ClassType> list = v.toList();
                if (hasNonArrayType(context, list)) {
                    return IllegalResult.SIGNATURE;
                }
                classTypes = list;
            }
            case UnknownResult<ClassType> _ -> {
                context.error("methodhandles.expected.arraytype");
                return IllegalResult.SIGNATURE;
            }
        }

        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        return NormalResult.signature(
            CollectionSupport.mapToStream(
                classTypes,
                ct -> new SignatureType(List.of(ct, intType), componentType(ct))
            )
        );
    }

    static ClassType componentType(final ClassType clazz) {
        return new ClassType(((ArrayType) clazz.type()).getComponentType());
    }
}
