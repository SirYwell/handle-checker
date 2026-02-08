package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record SequenceLayoutNode(
    BehaviorNode<LongType> elementCount,
    BehaviorNode<LayoutType> elementType
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LongType> elementCountResult = elementCount().evaluate(context);
        EvaluationResult<LayoutType> elementTypeResult = elementType().evaluate(context);
        if (EvaluationResult.anyIllegal(elementCountResult, elementTypeResult)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(elementCountResult, elementTypeResult)) {
            context.error("layout.sequence.unknown");
            return IllegalResult.LAYOUT;
        }
        List<LongType> elementCount = elementCountResult.toList();
        List<LayoutType> elementType = elementTypeResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LongType count : elementCount) {
            if (count.value() < 0) {
                context.error("layout.sequence.negative.count");
                return IllegalResult.LAYOUT;
            }
            for (LayoutType type : elementType) {
                if (type.size().value() % type.alignment().value() != 0) {
                    context.error("layout.sequence.alignment.mismatch");
                    return IllegalResult.LAYOUT;
                }
                result.add(new LayoutType.SequenceType(type, null, type.alignment(), count));
            }
        }
        return NormalResult.layout(result.build());
    }
}
