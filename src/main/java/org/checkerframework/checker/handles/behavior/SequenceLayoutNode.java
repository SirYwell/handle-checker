package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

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
