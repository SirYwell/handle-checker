package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.nullness.qual.Nullable;

public record FilterCoordinatesNode(AccessorNode target, IntNode pos, List<@Nullable SignatureNode> filters)
    implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return new FilterArgumentsNode.FilterClassTypeEvaluator<>(target(), pos(), filters(),
            Adapter.ACCESSOR_TYPE_ADAPTER)
            .evaluate(false, context);
    }
}
