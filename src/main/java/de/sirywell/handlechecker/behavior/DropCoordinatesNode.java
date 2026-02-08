package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.AccessorType;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.adapter.Adapter;

import java.util.List;

public record DropCoordinatesNode(
    BehaviorNode<AccessorType> target,
    BehaviorNode<IntType> pos,
    List<BehaviorNode<ClassType>> argTypes
) implements BehaviorNode<AccessorType> {

    @Override
    public EvaluationResult<AccessorType> evaluate(final EvaluationContext context) {
        return new InsertParameterTypesNode.InsertClassTypesEvaluator<>(
            Adapter.ACCESSOR_TYPE_ADAPTER,
            (nl, o) -> new AccessorType(nl, o.variableType(), false)
        ).evaluate(target(), pos(), argTypes(), context);
    }
}
