package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;

import java.util.List;
import java.util.stream.Stream;

public record DropCoordinatesNode(AccessorNode target, IntNode pos, List<ClassNode> argTypes) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return new InsertParameterTypesNode.InsertClassTypesEvaluator<>(AccessorType::coordinateTypes,
            (nl, o) -> new AccessorType(nl, o.variableType(), false))
            .evaluate(target(), pos(), argTypes(), context);
    }
}
