package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyPadding;
import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record AppendArgumentLayoutsNode(DescriptorNode descriptorNode, List<LayoutNode> argumentLayouts)
    implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(final EvaluationContext context) {
        if (anyPadding(argumentLayouts(), context)) {
            context.error("functiondescriptor.argument.padding");
            return Stream.empty();
        }
        Stream<DescriptorType> stream = descriptorNode().evaluate(context);
        return new AppendArgumentLayoutEvaluator<>(argumentLayouts(), DescriptorType::appendArgumentLayout)
            .evaluate(stream, context);
    }


    record AppendArgumentLayoutEvaluator<T>(List<LayoutNode> layoutNodes, BiFunction<T, LayoutType, T> appender) {

        Stream<T> evaluate(Stream<T> stream, EvaluationContext context) {
            for (final LayoutNode argumentLayout : layoutNodes()) {
                stream = stream.flatMap(signature -> appendArgumentLayout(signature, argumentLayout, context));
            }
            return stream;
        }

        Stream<T> appendArgumentLayout(final T signature, final LayoutNode layout, EvaluationContext context) {
            return layout.evaluate(context).map(sigLike -> appender().apply(signature, sigLike));
        }
    }
}
