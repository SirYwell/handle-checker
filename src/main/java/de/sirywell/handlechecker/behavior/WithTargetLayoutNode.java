package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record WithTargetLayoutNode(
    BehaviorNode<LayoutType> receiver,
    BehaviorNode<LayoutType> targetLayout
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        EvaluationResult<LayoutType> targetLayoutResult = targetLayout().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, targetLayoutResult)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(receiverResult, targetLayoutResult)) {
            return UnknownResult.LAYOUT;
        }
        List<LayoutType> receiver = receiverResult.toList();
        List<LayoutType> targetLayout = targetLayoutResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.AddressLayoutType alt)) {
                throw new IllegalStateException("invalid targetLayout() call");
            }
            for (LayoutType target : targetLayout) {
                result.add(alt.withTargetLayout(target));
            }
        }
        return NormalResult.layout(result.build());
    }
}
