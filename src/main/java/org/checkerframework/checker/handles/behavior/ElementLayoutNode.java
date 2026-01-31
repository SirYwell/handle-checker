package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record ElementLayoutNode(LayoutNode receiver) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        // as this method can only be called on sequence layouts, no call causes an error state -> TOP is fine
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.SequenceType sl)) {
                context.error("layout.elementlayout.not.sequence");
                return Stream.empty();
            }
            result.add(sl.elementType());
        }
        return result.build();
    }
}
