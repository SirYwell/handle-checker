package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;

public record WithInvokeExactBehaviorNode(BehaviorNode<AccessorType> receiver) implements BehaviorNode<AccessorType> {
    public static AccessorType makeExact(AccessorType accessorType) {
        if (!accessorType.exact()) {
            return new AccessorType(accessorType.coordinateTypes(), accessorType.variableType(), true);
        }
        return accessorType;
    }

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        EvaluationResult<AccessorType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<AccessorType>)) {
            return receiverResult;
        }
        List<AccessorType> receiver = receiverResult.toList();
        return NormalResult.accessor(
            CollectionSupport.mapToStream(receiver, WithInvokeExactBehaviorNode::makeExact)
        );
    }
}
