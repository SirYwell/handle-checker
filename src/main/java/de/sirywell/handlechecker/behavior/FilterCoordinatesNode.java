package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.type.adapter.Adapter;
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
