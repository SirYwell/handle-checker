package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record PaddingLayoutNode(LongNode size) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LongType> size = size().evaluate(context).toList();
        if (context.failIfAnyUnknown(size)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LongType s : size) {
            if (s.value() <= 0) {
                context.error("layout.padding.nonpositive.size");
                return Stream.empty();
            }
            result.add(new LayoutType.PaddingLayoutType(s, new LongType(1), null));
        }
        return result.build();
    }
}
