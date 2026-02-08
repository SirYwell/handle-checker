package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.adapter.Adapter;

import java.util.List;

public record InsertCoordinatesNode(
    BehaviorNode<AccessorType> target,
    BehaviorNode<IntType> pos,
    List<ClassType> values
)
    implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        return InsertArgumentsNode.insertObjects(target(), pos(), values(), context, Adapter.ACCESSOR_TYPE_ADAPTER);
    }
}
