package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.Objects;

public record ReturnLayoutNode(BehaviorNode<DescriptorType> receiver) implements BehaviorNode<LayoutType> {

    @Override
    public EvaluationResult<LayoutType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> receiverResult = receiver().evaluate(context);
        if (receiverResult instanceof IllegalResult<DescriptorType>) {
            return IllegalResult.LAYOUT;
        }
        if (receiverResult instanceof UnknownResult<DescriptorType>) {
            // overapproximate result
            return UnknownResult.LAYOUT;
        }
        List<DescriptorType> receiver = receiverResult.toList();
        return NormalResult.layout(
            CollectionSupport.mapToStream(receiver, DescriptorType::resultLayout)
                .filter(Objects::nonNull)
        );
    }
}
