package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record DropCoordinatesNode(AccessorNode target, IntNode pos, List<ClassNode> argTypes) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        List<AccessorType> target = target().evaluate(context).toList();
        List<IntType> pos = pos().evaluate(context).toList();
        List<List<ClassType>> argTypes = CollectionSupport.map(argTypes(), ClassNode::types);
        if (context.failIfAnyUnknown(target, pos) || context.failIfAnyUnknown(argTypes)) {
            return Stream.empty();
        }
        return new InsertParameterTypesNode.InsertClassTypesEvaluator<>(AccessorType::coordinateTypes,
            (nl, o) -> new AccessorType(nl, o.variableType(), false))
            .evaluate(target, pos, argTypes, context);
    }
}
