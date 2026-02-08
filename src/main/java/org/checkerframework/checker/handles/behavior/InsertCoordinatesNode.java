package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.adapter.Adapter;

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
