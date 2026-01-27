package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record WithoutTargetLayoutNode(LayoutNode receiver) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver)) {
            return Stream.empty();
        }
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.AddressLayoutType alt)) {
                context.error("layout.withouttargetlayout.receiver.not.address");
                return Stream.empty();
            }
            result.add(alt.withTargetLayout(null));
        }
        return result.build();
    }
}
