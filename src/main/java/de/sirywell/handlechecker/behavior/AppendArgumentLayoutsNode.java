package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.DescriptorType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public record AppendArgumentLayoutsNode(
    BehaviorNode<DescriptorType> descriptorNode,
    List<BehaviorNode<LayoutType>> argumentLayouts
) implements BehaviorNode<DescriptorType> {

    @Override
    public EvaluationResult<DescriptorType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> descriptorResult = descriptorNode().evaluate(context);
        List<EvaluationResult<LayoutType>> argumentResults = CollectionSupport.map(
            argumentLayouts(),
            ln -> ln.evaluate(context)
        );
        List<List<LayoutType>> argumentLayouts = new ArrayList<>();
        for (EvaluationResult<LayoutType> argumentResult : argumentResults) {
            switch (argumentResult) {
                case IllegalResult<LayoutType> _ -> {
                    return IllegalResult.DESCRIPTOR;
                }
                case NormalResult<LayoutType> v -> {
                    List<LayoutType> list = v.toList();
                    if (CollectionSupport.any(list, lt -> lt instanceof LayoutType.PaddingLayoutType)) {
                        context.error("functiondescriptor.argument.padding");
                        return IllegalResult.DESCRIPTOR;
                    }
                    argumentLayouts.add(list);
                }
                case UnknownResult<LayoutType> _ -> {
                    context.error("functiondescriptor.argument.padding");
                    return IllegalResult.DESCRIPTOR;
                }
            }
        }
        List<DescriptorType> descriptorType;
        switch (descriptorResult) {
            case IllegalResult<DescriptorType> _ -> {
                return IllegalResult.DESCRIPTOR;
            }
            case NormalResult<DescriptorType> v -> descriptorType = v.toList();
            case UnknownResult<DescriptorType> _ -> {
                // we know the arguments to append are valid, so all possible descriptors is a good approximation
                return UnknownResult.DESCRIPTOR;
            }
        }
        var stream = new AppendArgumentLayoutEvaluator<>(argumentLayouts, DescriptorType::appendArgumentLayout)
            .evaluate(descriptorType)
            .stream();
        return NormalResult.descriptor(stream);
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
    }
}
