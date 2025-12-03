package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record FunctionDescriptorOfNode(LayoutNode resLayout, List<LayoutNode> argLayouts) implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(EvaluationContext context) {
        List<LayoutType> resLayout = resLayout().evaluate(context).toList();
        Stream<DescriptorType> result = Stream.empty();
        for (LayoutType res : resLayout) {
            DirectDescriptorNode tmpNode = new DirectDescriptorNode(List.of(new DescriptorType(res, List.of())));
            result = Stream.concat(result, new AppendArgumentLayoutsNode(tmpNode, argLayouts()).evaluate(context));
        }
        return result;
    }
}
