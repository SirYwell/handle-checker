package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record ReturnLayoutNode(DescriptorNode receiver) implements LayoutNode {

    @Override
    public Stream<LayoutType> evaluate(final EvaluationContext context) {
        List<DescriptorType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(receiver, DescriptorType::resultLayout);
    }
}
