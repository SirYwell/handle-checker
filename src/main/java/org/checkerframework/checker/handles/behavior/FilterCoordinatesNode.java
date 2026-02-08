package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;

public record FilterCoordinatesNode(
    BehaviorNode<AccessorType> target,
    BehaviorNode<IntType> pos,
    List<@Nullable BehaviorNode<SignatureType>> filters
) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        return new FilterArgumentsNode.FilterClassTypeEvaluator<>(target(), pos(), filters(),
            Adapter.ACCESSOR_TYPE_ADAPTER)
            .evaluate(context);
    }
}
