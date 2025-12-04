package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record ReturnLayoutNode(DescriptorNode receiver) implements LayoutNode {

    @Override
    public Stream<LayoutType> evaluate(final EvaluationContext context) {
        return receiver().evaluate(context).map(DescriptorType::resultLayout);
    }
}
