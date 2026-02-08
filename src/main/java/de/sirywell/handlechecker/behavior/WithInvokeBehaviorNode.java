package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.List;

public record WithInvokeBehaviorNode(BehaviorNode<AccessorType> receiver) implements BehaviorNode<AccessorType> {
    public static AccessorType makeInexact(AccessorType accessorType) {
        if (accessorType.exact()) {
            return new AccessorType(accessorType.coordinateTypes(), accessorType.variableType(), false);
        }
        return accessorType;
    }

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        EvaluationResult<AccessorType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<AccessorType>)) {
            // unknown -> unknown
            return receiverResult;
        }
        List<AccessorType> receiver = receiverResult.toList();
        return NormalResult.accessor(
            CollectionSupport.mapToStream(receiver, WithInvokeBehaviorNode::makeInexact)
        );
    }
}
