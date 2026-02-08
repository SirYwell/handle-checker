package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record ElementLayoutNode(BehaviorNode<LayoutType> receiver) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        // as this method can only be called on sequence layouts, no call causes an error state
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<LayoutType>)) {
            return receiverResult;
        }
        List<LayoutType> receiver = receiverResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.SequenceType sl)) {
                context.error("layout.elementlayout.not.sequence");
                return IllegalResult.LAYOUT;
            }
            result.add(sl.elementType());
        }
        return NormalResult.layout(result.build());
    }
}
