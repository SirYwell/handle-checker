package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record WithElementCountNode(
    BehaviorNode<LayoutType> receiver,
    BehaviorNode<LongType> count
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        EvaluationResult<LongType> countResult = count().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, countResult)) {
            return IllegalResult.LAYOUT;
        }
        if (countResult instanceof UnknownResult<LongType>) {
            context.error("layout.sequence.elementcount.negative");
            return IllegalResult.LAYOUT;
        }
        if (receiverResult instanceof UnknownResult<LayoutType>) {
            // overapproximate
            return UnknownResult.LAYOUT;
        }
        List<LayoutType> receiver = receiverResult.toList();
        List<LongType> count = countResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType r : receiver) {
            if (!(r instanceof LayoutType.SequenceType sl)) {
                throw new IllegalStateException("not a sequence type");
            }
            for (LongType c : count) {
                if (c.value() < 0) {
                    context.error("layout.sequence.elementcount.negative");
                    return IllegalResult.LAYOUT;
                }
                result.add(sl.withElementCount(c));
            }
        }
        return NormalResult.layout(result.build());
    }
}
