package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Stream;

public record SequenceLayoutNode(LongNode elementCount, LayoutNode elementType) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LongType> elementCount = elementCount().evaluate(context).toList();
        List<LayoutType> elementType = elementType().evaluate(context).toList();
        if (context.failIfAnyEmpty(elementCount, elementType)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LongType count : elementCount) {
            if (count.value() < 0) {
                context.error("layout.sequence.negative.count");
                return Stream.empty();
            }
            for (LayoutType type : elementType) {
                if (type.size().value() % type.alignment().value() != 0) {
                    context.error("layout.sequence.alignment.mismatch");
                    return Stream.empty();
                }
                result.add(new LayoutType.SequenceType(type, null, type.alignment(), count));
            }
        }
        return result.build();
    }
}
