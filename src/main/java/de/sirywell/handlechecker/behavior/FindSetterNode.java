package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record FindSetterNode(
    BehaviorNode<ClassType> owner,
    BehaviorNode<ClassType> fieldType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<ClassType> ownerResult = owner().evaluate(context);
        EvaluationResult<ClassType> fieldTypeResult = fieldType().evaluate(context);
        if (EvaluationResult.anyIllegal(ownerResult, fieldTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(ownerResult, fieldTypeResult)) {
            context.error("methodhandles.findfield.void");
            return IllegalResult.SIGNATURE;
        }
        List<ClassType> owners = ownerResult.toList();
        List<ClassType> fieldTypes = fieldTypeResult.toList();
        if (!NodeSupport.allReference(owners)) {
            context.error("methodhandles.findfield.owner.reference");
            return IllegalResult.SIGNATURE;
        } else if (NodeSupport.anyVoid(fieldTypes, context)) {
            context.error("methodhandles.findfield.field.void");
            return IllegalResult.SIGNATURE;
        }
        final ClassType voidType = new ClassType(context.voidType());
        return NormalResult.signature(
            CollectionSupport.crossProduct(
                owners,
                fieldTypes,
                (owner, fieldType) -> new SignatureType(List.of(owner, fieldType), voidType)
            )
        );
    }
}
