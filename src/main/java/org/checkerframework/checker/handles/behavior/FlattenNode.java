package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record FlattenNode(LayoutNode receiver) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.SequenceType sl)) {
                context.error("layout.elementlayout.not.sequence");
                return Stream.empty();
            }
            LayoutType.SequenceType layout = findNonSequenceLayout(sl, sl.elementCount());
            result.add(layout);
        }
        return result.build();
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
