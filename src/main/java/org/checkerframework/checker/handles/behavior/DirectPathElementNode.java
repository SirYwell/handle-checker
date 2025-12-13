package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;
import java.util.stream.Stream;

public record DirectPathElementNode(List<PathElementType> descriptors) implements PathElementNode {

    @Override
    public Stream<PathElementType> evaluate(final EvaluationContext context) {
        return descriptors().stream();
    }
}
