package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record WithByteAlignmentNode(LayoutNode receiver, LongNode alignment) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<LongType> alignment = alignment().evaluate(context).toList();
        if (context.failIfAnyUnknown(receiver, alignment)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            for (LongType longType : alignment) {
                if (invalidAlignment(layoutType, longType, context)) {
                    return Stream.empty();
                }
                result.add(layoutType.withAlignment(longType));
            }
        }
        return result.build();
    }

    private boolean invalidAlignment(LayoutType layoutType, LongType longType, EvaluationContext context) {
        if (longType.value() < 0) {
            context.error("layout.alignment.negative");
            return true;
        }
        if (Long.bitCount(longType.value()) != 1) {
            context.error("layout.alignment.not.power.of.2");
            return true;
        }
        return !layoutType.alignmentCompatible(longType.value());
    }
}
