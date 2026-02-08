package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;

public record FindVarHandle(
    BehaviorNode<ClassType> owner,
    BehaviorNode<StringType> name,
    BehaviorNode<ClassType> fieldType
) implements BehaviorNode<AccessorType> {
    @Override
    public EvaluationResult<AccessorType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> ownerResult = owner().evaluate(context);
        EvaluationResult<ClassType> fieldTypeResult = fieldType().evaluate(context);
        if (EvaluationResult.anyIllegal(ownerResult, fieldTypeResult)) {
            return IllegalResult.ACCESSOR;
        }
        if (EvaluationResult.anyUnknown(ownerResult, fieldTypeResult)) {
            context.error("methodhandles.findfield.void");
            return IllegalResult.ACCESSOR;
        }
        List<ClassType> owners = ownerResult.toList();
        List<ClassType> fieldTypes = fieldTypeResult.toList();
        if (!NodeSupport.allReference(owners)) {
            context.error("methodhandles.findfield.owner.reference");
            return IllegalResult.ACCESSOR;
        } else if (NodeSupport.anyVoid(fieldTypes, context)) {
            context.error("methodhandles.findfield.field.void");
            return IllegalResult.ACCESSOR;
        }
        return NormalResult.accessor(
            CollectionSupport.crossProduct(
                owners,
                fieldTypes,
                (component, f) -> new AccessorType(List.of(component), f, false)
            )
        );
    }
}
