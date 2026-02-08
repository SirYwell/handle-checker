package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;

import java.util.List;

public record InvokeNode(
    BehaviorNode<SignatureType> receiver,
    List<ClassType> staticArgumentTypes,
    ClassType staticReturnType
) implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public EvaluationResult<ClassType> evaluate(final EvaluationContext context) {
        final AsTypeNode asTypeNode = new AsTypeNode(
            receiver(),
            new NormalNode<>(
                SignatureType.class,
                List.of(new SignatureType(staticArgumentTypes(), staticReturnType()))
            )
        );
        return new InvokeExactNode(asTypeNode, staticArgumentTypes(), staticReturnType(), true, false)
            .evaluate(context);
    }
}
