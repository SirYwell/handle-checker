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

import static org.checkerframework.checker.handles.behavior.ArrayConstructorNode.hasNonArrayType;
import static org.checkerframework.checker.handles.behavior.ArrayElementGetterNode.componentType;

public record ArrayElementVarHandleNode(BehaviorNode<ClassType> arrayClass) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> arrayClassResult = arrayClass().evaluate(context);
        List<ClassType> classTypes;
        switch (arrayClassResult) {
            case IllegalResult<ClassType> _ -> {
                return IllegalResult.ACCESSOR;
            }
            case NormalResult<ClassType> v -> {
                List<ClassType> list = v.toList();
                if (hasNonArrayType(context, list)) {
                    return IllegalResult.ACCESSOR;
                }
                classTypes = list;
            }
            case UnknownResult<ClassType> _ -> {
                context.error("methodhandles.expected.arraytype");
                return IllegalResult.ACCESSOR;
            }
        }

        ClassType intType = new ClassType(context.primitiveType(TypeKind.INT));
        return NormalResult.accessor(
            CollectionSupport.mapToStream(
                classTypes,
                ct -> new AccessorType(List.of(ct, intType), componentType(ct), false)
            )
        );
    }
}
