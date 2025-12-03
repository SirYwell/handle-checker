package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;

import java.util.List;
import java.util.stream.Stream;

public record DirectDescriptorNode(List<DescriptorType> descriptors) implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(final EvaluationContext context) {
        return descriptors().stream();
    }
}
