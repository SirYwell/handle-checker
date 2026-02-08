package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.DescriptorType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.util.CollectionSupport;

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
