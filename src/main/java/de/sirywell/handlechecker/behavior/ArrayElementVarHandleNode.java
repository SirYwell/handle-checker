package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;

import static de.sirywell.handlechecker.behavior.ArrayConstructorNode.hasNonArrayType;
import static de.sirywell.handlechecker.behavior.ArrayElementGetterNode.componentType;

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
