package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record WithTargetLayoutNode(LayoutNode receiver, LayoutNode targetLayout) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<LayoutType> targetLayout = targetLayout().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver, targetLayout)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.AddressLayoutType alt)) {
                context.error("layout.withtargetlayout.receiver.not.address");
                return Stream.empty();
            }
            for (LayoutType target : targetLayout) {
                result.add(alt.withTargetLayout(target));
            }
        }
        return result.build();
    }
}
