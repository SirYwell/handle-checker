package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LongType;
import org.checkerframework.checker.handles.type.PathElementType;

import java.util.List;
import java.util.stream.Stream;

public record SequenceElementByRangeNode(LongNode start, LongNode step) implements PathElementNode {
    @Override
    public Stream<PathElementType> evaluate(EvaluationContext context) {
        List<LongType> start = start().evaluate(context).toList();
        List<LongType> step = step().evaluate(context).toList();
        if (context.failIfAnyUnknown(start, step)) {
            return Stream.empty();
        }
        Stream.Builder<PathElementType> result = Stream.builder();
        for (LongType sta : start) {
            for (LongType ste : step) {
                if (sta.value() < 0) {
                    context.error("layout.sequence.range.start.negative");
                    return Stream.empty();
                }
                if (ste.value() == 0) {
                    context.error("layout.sequence.range.step.zero");
                    return Stream.empty();
                }
                result.add(new PathElementType.RangeSequenceElementType(sta, ste));
            }
        }
        return result.build();
    }
}
