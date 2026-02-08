package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.util.CollectionSupport;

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
