package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import java.util.List;

public record ZeroNode(BehaviorNode<ClassType> classNode) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(EvaluationContext context) {
        EvaluationResult<ClassType> result = classNode().evaluate(context);
        return switch (result) {
            case IllegalResult<ClassType> _ -> IllegalResult.SIGNATURE;
            case NormalResult<ClassType>(_, var values) ->
                NormalResult.signature(values.map(ct -> new SignatureType(List.of(), ct)));
            case UnknownResult<ClassType> _ -> UnknownResult.SIGNATURE;
        };
    }
}
