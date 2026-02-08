package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;

public record ArrayConstructorNode(BehaviorNode<ClassType> arrayClass) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> arrayClassResult = arrayClass().evaluate(context);
        List<ClassType> classType;
        switch (arrayClassResult) {
            case IllegalResult<ClassType> _ -> {
                return IllegalResult.SIGNATURE;
            }
            case NormalResult<ClassType> v -> {
                List<ClassType> list = v.toList();
                if (hasNonArrayType(context, list)) {
                    return IllegalResult.SIGNATURE;
                }
                classType = list;
            }
            case UnknownResult<ClassType> _ -> {
                context.error("methodhandles.expected.arraytype");
                return IllegalResult.SIGNATURE;
            }
        }

        ClassType intType = new ClassType(context.processingEnv().getTypeUtils().getPrimitiveType(TypeKind.INT));
        List<ClassType> parameters = List.of(intType);
        return NormalResult.signature(
            CollectionSupport.mapToStream(classType, ct -> new SignatureType(parameters, ct))
        );
    }

    static boolean hasNonArrayType(EvaluationContext context, List<ClassType> classType) {
        if (CollectionSupport.any(classType, ct -> ct.type().getKind() != TypeKind.ARRAY)) {
            context.error("methodhandles.expected.arraytype");
            return true;
        }
        return false;
    }
}
