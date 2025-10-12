package org.checkerframework.checker.handles.behavior;

import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.AccessorType;

public record WithInvokeExactBehaviorNode(AccessorNode receiver) implements AccessorNode {
    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context)
            .map(accessorType -> {
                if (!accessorType.exact()) {
                    return new AccessorType(accessorType.coordinateTypes(), accessorType.variableType(), true);
                }
                return accessorType;
            });
    }
}
