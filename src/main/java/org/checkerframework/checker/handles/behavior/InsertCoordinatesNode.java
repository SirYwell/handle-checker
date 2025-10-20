package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.adapter.Adapter;

public record InsertCoordinatesNode(AccessorNode target, IntNode pos, List<ClassType> values)
    implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return InsertArgumentsNode.insertObjects(target(), pos(), values(), context, Adapter.ACCESSOR_TYPE_ADAPTER);
    }
}
