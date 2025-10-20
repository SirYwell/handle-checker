package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;

public record WithInvokeBehaviorNode(AccessorNode receiver) implements AccessorNode {
    public static AccessorType makeInexact(AccessorType accessorType) {
        if (accessorType.exact()) {
            return new AccessorType(accessorType.coordinateTypes(), accessorType.variableType(), false);
        }
        return accessorType;
    }

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(WithInvokeBehaviorNode::makeInexact);
    }
}
