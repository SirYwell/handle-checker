package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record WithElementCountNode(LayoutNode receiver, LongNode count) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<LongType> count = count().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver, count)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType r : receiver) {
            if (!(r instanceof LayoutType.SequenceType sl)) {
                context.error("layout.withelementcount.receiver.not.sequence");
                return Stream.empty();
            }
            for (LongType c : count) {
                if (c.value() < 0) {
                    context.error("layout.sequence.elementcount.negative");
                    return Stream.empty();
                }
                result.add(sl.withElementCount(c));
            }
        }
        return result.build();
    }
}
