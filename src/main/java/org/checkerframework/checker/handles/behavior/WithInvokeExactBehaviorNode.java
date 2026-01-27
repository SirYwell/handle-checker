package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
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
        List<AccessorType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(receiver, WithInvokeExactBehaviorNode::makeExact);
    }
}
