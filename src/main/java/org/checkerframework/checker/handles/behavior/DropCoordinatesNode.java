package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.adapter.Adapter;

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
