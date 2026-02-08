package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;

public record IdentityNode(BehaviorNode<ClassType> type) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<ClassType> typeResult = type().evaluate(context);
        if (typeResult instanceof IllegalResult<ClassType>) {
            return IllegalResult.SIGNATURE;
        }
        if (typeResult instanceof UnknownResult<ClassType>) {
            context.error("methodhandles.identity.void");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> result = new ArrayList<>();
        List<ClassType> classTypes = typeResult.toList();
        for (ClassType type : classTypes) {
            if (type.type().getKind() == TypeKind.VOID) {
                context.error("methodhandles.identity.void");
                return IllegalResult.SIGNATURE;
            }
            result.add(new SignatureType(List.of(type), type));
        }
        return NormalResult.signature(result.stream());
    }

}
