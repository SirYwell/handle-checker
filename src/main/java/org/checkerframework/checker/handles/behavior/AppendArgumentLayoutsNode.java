package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyPadding;
import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record AppendArgumentLayoutsNode(DescriptorNode descriptorNode, List<LayoutNode> argumentLayouts)
    implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(final EvaluationContext context) {
        List<List<LayoutType>> argumentLayouts = CollectionSupport.map(
            argumentLayouts(),
            ln -> ln.evaluate(context).toList()
        );
        if (anyPadding(argumentLayouts, context)) {
            context.error("functiondescriptor.argument.padding");
            return Stream.empty();
        }
        List<DescriptorType> descriptorType = descriptorNode().evaluate(context).toList();
        if (context.failIfAnyUnknown(descriptorType) || context.failIfAnyUnknown(argumentLayouts)) {
            return Stream.empty();
        }
        return new AppendArgumentLayoutEvaluator<>(argumentLayouts, DescriptorType::appendArgumentLayout)
            .evaluate(descriptorType)
            .stream();
    }


    record AppendArgumentLayoutEvaluator<T>(List<List<LayoutType>> layoutNodes, BiFunction<T, LayoutType, T> appender) {

        List<T> evaluate(List<T> stream) {
            for (List<LayoutType> argumentLayout : layoutNodes()) {
                stream = CollectionSupport.crossProduct(
                    stream,
                    argumentLayout,
                    (a, b) -> appender().apply(a, b)
                ).toList();
            }
            return stream;
        }

        List<T> appendArgumentLayout(final T signature, final List<LayoutType> layout) {
            return CollectionSupport.map(layout, sigLike -> appender().apply(signature, sigLike));
        }
    }
}
