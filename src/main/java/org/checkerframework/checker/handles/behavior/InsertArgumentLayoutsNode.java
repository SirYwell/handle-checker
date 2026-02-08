package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyPadding;

public record InsertArgumentLayoutsNode(
    BehaviorNode<DescriptorType> receiver,
    BehaviorNode<IntType> index,
    List<BehaviorNode<LayoutType>> insertedTypes
) implements BehaviorNode<DescriptorType> {

    @Override
    public EvaluationResult<DescriptorType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> receiverResult = receiver().evaluate(context);
        EvaluationResult<IntType> indexResult = index().evaluate(context);
        List<EvaluationResult<LayoutType>> newLayoutTypesResults = CollectionSupport.map(
            insertedTypes(),
            ln -> ln.evaluate(context)
        );
        if (EvaluationResult.anyIllegal(receiverResult, indexResult)
            || EvaluationResult.anyIllegal(newLayoutTypesResults)) {
            return IllegalResult.DESCRIPTOR;
        }
        if (EvaluationResult.anyUnknown(newLayoutTypesResults)) {
            context.error("functiondescriptor.argument.padding");
            return IllegalResult.DESCRIPTOR;
        }
        if (EvaluationResult.anyUnknown(receiverResult, indexResult)) {
            context.error("functiondescriptor.argument.index");
            return IllegalResult.DESCRIPTOR;
        }
        List<List<LayoutType>> newLayoutTypes = CollectionSupport.map(newLayoutTypesResults, EvaluationResult::toList);
        if (anyPadding(newLayoutTypes, context)) {
            context.error("functiondescriptor.argument.padding");
            return IllegalResult.DESCRIPTOR;
        }
        List<DescriptorType> receiver = receiverResult.toList();
        List<IntType> index = indexResult.toList();
        BiFunction<DescriptorType, LayoutType, DescriptorType> appender = (descriptor, layoutType) -> {
            final List<LayoutType> classTypes = descriptor.argumentLayouts();
            List<LayoutType> nl = CollectionSupport.append(classTypes, layoutType);
            return new DescriptorType(descriptor.resultLayout(), nl);
        };
        Stream<DescriptorType> result = Stream.empty();
        for (DescriptorType descriptor : receiver) {
            for (IntType idx : index) {
                final List<LayoutType> layoutTypes = descriptor.argumentLayouts();
                if (layoutTypes.size() < idx.value() || idx.value() < 0) {
                    context.error("functiondescriptor.argument.index");
                    return IllegalResult.DESCRIPTOR;
                }
                List<LayoutType> nl = layoutTypes.subList(0, idx.value());
                DescriptorType leading = new DescriptorType(descriptor.resultLayout(), nl);
                List<LayoutType> trailing =
                    layoutTypes.subList(idx.value(), layoutTypes.size());
                var r = new AppendArgumentLayoutsNode.AppendArgumentLayoutEvaluator<>(newLayoutTypes, appender)
                    .evaluate(List.of(leading))
                    .stream()
                    .map(appended -> {
                        for (final LayoutType classType : trailing) {
                            appended = appender.apply(appended, classType);
                        }
                        return appended;
                    });
                result = Stream.concat(result, r);
            }
        }
        return NormalResult.descriptor(result);
    }
}
