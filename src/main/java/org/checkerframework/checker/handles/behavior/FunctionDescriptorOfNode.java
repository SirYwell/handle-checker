package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record FunctionDescriptorOfNode(@Nullable LayoutNode resLayout, List<LayoutNode> argLayouts) implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(EvaluationContext context) {
        // intentional null in list, be careful
        List<LayoutType> resLayout = resLayout() == null
            ? Collections.singletonList(null)
            : resLayout().evaluate(context).toList();
        if (context.failIfAnyUnknown(resLayout)) {
            return Stream.empty();
        }
        Stream<DescriptorType> result = Stream.empty();
        for (LayoutType res : resLayout) {
            if (res instanceof LayoutType.PaddingLayoutType) {
                context.error("functiondescriptor.return.padding");
                return Stream.empty();
            }
            DirectDescriptorNode tmpNode = new DirectDescriptorNode(List.of(new DescriptorType(res, List.of())));
            result = Stream.concat(result, new AppendArgumentLayoutsNode(tmpNode, argLayouts()).evaluate(context));
        }
        return result;
    }
}
