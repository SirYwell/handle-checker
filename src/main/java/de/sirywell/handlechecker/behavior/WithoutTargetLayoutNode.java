package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record WithoutTargetLayoutNode(BehaviorNode<LayoutType> receiver) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<LayoutType>)) {
            return receiverResult;
        }
        List<LayoutType> receiver = receiverResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.AddressLayoutType alt)) {
                throw new IllegalStateException("invalid targetLayout() call");
            }
            result.add(alt.withTargetLayout(null));
        }
        return NormalResult.layout(result.build());
    }
}
