package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyPadding;
import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record InsertArgumentLayoutsNode(DescriptorNode receiver, IntNode index, List<LayoutNode> insertedTypes)
    implements DescriptorNode {

    @Override
    public Stream<DescriptorType> evaluate(final EvaluationContext context) {
        List<List<LayoutType>> newLayoutTypes = CollectionSupport.map(
            insertedTypes(),
            ln -> ln.evaluate(context).toList()
        );
        if (anyPadding(newLayoutTypes, context)) {
            context.checker().reportError(context.tree(), "functiondescriptor.argument.padding");
            return Stream.empty();
        }
        List<DescriptorType> receiver = receiver().evaluate(context).toList();
        List<IntType> index = index().evaluate(context).toList();
        if (context.failIfAnyUnknown(receiver, index) || context.failIfAnyUnknown(newLayoutTypes)) {
            return Stream.empty();
        }
        BiFunction<DescriptorType, LayoutType, DescriptorType> appender = (descriptor, layoutType) -> {
            final List<LayoutType> classTypes = descriptor.argumentLayouts();
            List<LayoutType> nl = CollectionSupport.append(classTypes, layoutType);
            return new DescriptorType(descriptor.resultLayout(), nl);
        };
        return this.receiver().evaluate(context)
            .flatMap(descriptor -> this.index().evaluate(context)
                .flatMap(idx -> {
                    final List<LayoutType> layoutTypes = descriptor.argumentLayouts();
                    if (layoutTypes.size() < idx.value() || idx.value() < 0) {
                        context.checker().reportError(context.tree(), "functiondescriptor.argument.index", idx.value());
                        return Stream.empty();
                    }
                    List<LayoutType> nl = layoutTypes.subList(0, idx.value());
                    DescriptorType leading = new DescriptorType(descriptor.resultLayout(), nl);
                    List<LayoutType> trailing =
                        layoutTypes.subList(idx.value(), layoutTypes.size());
                    return new AppendArgumentLayoutsNode.AppendArgumentLayoutEvaluator<>(newLayoutTypes, appender)
                        .evaluate(List.of(leading))
                        .stream()
                        .map(appended -> {
                            for (final LayoutType classType : trailing) {
                                appended = appender.apply(appended, classType);
                            }
                            return appended;
                        });
                }));
    }
}
