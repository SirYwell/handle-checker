package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/// null newReturnLayout means dropReturnLayout
public record ChangeReturnLayoutNode(DescriptorNode receiver,
                                     @Nullable LayoutNode newReturnLayout) implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(final EvaluationContext context) {
        List<LayoutType> newReturnLayout;
        if (newReturnLayout() != null) {
            newReturnLayout = newReturnLayout().evaluate(context).toList();
        } else {
            newReturnLayout = Collections.singletonList(null);
        }
        for (LayoutType layoutType : newReturnLayout) {
            if (layoutType instanceof LayoutType.PaddingLayoutType) {
                context.error("functiondescriptor.return.padding");
                return Stream.empty();
            }
        }
        return receiver().evaluate(context)
            .flatMap(descriptor -> changeReturnLayout(descriptor, newReturnLayout));
    }

    private Stream<DescriptorType> changeReturnLayout(
        DescriptorType descriptor,
        List<@Nullable LayoutType> newReturnLayout
    ) {
        return newReturnLayout.stream().map(type -> new DescriptorType(type, descriptor.argumentLayouts()));
    }
}
