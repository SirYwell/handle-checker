package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;

import static de.sirywell.handlechecker.behavior.ArrayConstructorNode.hasNonArrayType;
import static de.sirywell.handlechecker.behavior.ArrayElementGetterNode.componentType;

public record ArrayElementSetterNode(BehaviorNode<ClassType> arrayClass) implements BehaviorNode<SignatureType> {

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
        ClassType voidType = new ClassType(context.processingEnv().getTypeUtils().getNoType(TypeKind.VOID));
        return NormalResult.signature(
            CollectionSupport.mapToStream(
                classTypes,
                ct -> new SignatureType(List.of(ct, intType, componentType(ct)), voidType)
            )
        );
    }
}
