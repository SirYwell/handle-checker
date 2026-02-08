package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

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
