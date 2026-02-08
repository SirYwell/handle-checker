package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;

import java.util.List;
import java.util.stream.Stream;

public record WithTargetLayoutNode(
    BehaviorNode<LayoutType> receiver,
    BehaviorNode<LayoutType> targetLayout
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        EvaluationResult<LayoutType> targetLayoutResult = targetLayout().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, targetLayoutResult)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(receiverResult, targetLayoutResult)) {
            return UnknownResult.LAYOUT;
        }
        List<LayoutType> receiver = receiverResult.toList();
        List<LayoutType> targetLayout = targetLayoutResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            if (!(layoutType instanceof LayoutType.AddressLayoutType alt)) {
                throw new IllegalStateException("invalid targetLayout() call");
            }
            for (LayoutType target : targetLayout) {
                result.add(alt.withTargetLayout(target));
            }
        }
        return NormalResult.layout(result.build());
    }
}
