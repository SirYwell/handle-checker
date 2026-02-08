package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.StringType;
import de.sirywell.handlechecker.util.CollectionSupport;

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
