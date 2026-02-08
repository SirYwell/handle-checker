package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import javax.lang.model.util.Types;
import java.util.List;

public record ConstantNode(BehaviorNode<ClassType> type, ClassType staticObjectType) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        final Types types = context.processingEnv().getTypeUtils();
        EvaluationResult<ClassType> typeResult = type().evaluate(context);
        if (typeResult instanceof IllegalResult<ClassType>) {
            return IllegalResult.SIGNATURE;
        }
        if (typeResult instanceof UnknownResult<ClassType>) {
            // no proof for compatibility
            context.error("methodhandles.constant.incompatible");
            return IllegalResult.SIGNATURE;
        }
        List<ClassType> type = typeResult.toList();
        if (CollectionSupport.any(type,
                ct -> !types.isAssignable(staticObjectType().type(), ct.type()))) {
            context.error("methodhandles.constant.incompatible");
            return IllegalResult.SIGNATURE;
        }
        return NormalResult.signature(CollectionSupport.mapToStream(type, ct -> new SignatureType(List.of(), ct)));
    }
}
