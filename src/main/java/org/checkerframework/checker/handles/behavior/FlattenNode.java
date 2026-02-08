package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record FlattenNode(BehaviorNode<LayoutType> receiver) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        if (!(receiverResult instanceof NormalResult<LayoutType>)) {
            // flatten has no error state, unknown is fine
            return receiverResult;
        }
        List<LayoutType> receiver = receiverResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.SequenceType sl)) {
                context.error("layout.elementlayout.not.sequence");
                return IllegalResult.LAYOUT;
            }
            LayoutType.SequenceType layout = findNonSequenceLayout(sl, sl.elementCount());
            result.add(layout);
        }
        return NormalResult.layout(result.build());
    }

    /// Despite the name, the result is a SequenceType, as we wrap it again before returning
    private static LayoutType.SequenceType findNonSequenceLayout(LayoutType.SequenceType sl, LongType elementCount) {
        if (sl.elementType() instanceof LayoutType.SequenceType nested) {
            LongType newCount = elementCount.mul(nested.elementCount());
            return findNonSequenceLayout(nested, newCount);
        } else {
            return new LayoutType.SequenceType(sl.elementType(), null, sl.elementType().alignment(), elementCount);
        }
    }
}
