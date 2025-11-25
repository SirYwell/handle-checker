package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;

import java.util.stream.Stream;

public record WithInvokeExactBehaviorNode(AccessorNode receiver) implements AccessorNode {
    public static AccessorType makeExact(AccessorType accessorType) {
        if (!accessorType.exact()) {
            return new AccessorType(accessorType.coordinateTypes(), accessorType.variableType(), true);
        }
        return accessorType;
    }

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(WithInvokeExactBehaviorNode::makeExact);
    }
}
