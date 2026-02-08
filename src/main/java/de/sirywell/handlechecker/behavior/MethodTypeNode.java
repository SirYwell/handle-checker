package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import java.util.List;

public record MethodTypeNode(List<BehaviorNode<ClassType>> arguments) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        SignatureType baseSignature = context.baseSignature();
        BehaviorNode<ClassType> retType = arguments().getFirst();
        EvaluationResult<SignatureType> changeResult = new ChangeReturnTypeNode(
            new NormalNode<>(SignatureType.class, List.of(baseSignature)), retType
        ).evaluate(context);
        if (!(changeResult instanceof NormalResult<SignatureType>)) {
            return changeResult;
        }
        List<BehaviorNode<ClassType>> tail = arguments().subList(1, arguments().size());
        return new AppendParameterTypesNode(new NormalNode<>(SignatureType.class, changeResult.toList()), tail)
            .evaluate(context);
    }
}
