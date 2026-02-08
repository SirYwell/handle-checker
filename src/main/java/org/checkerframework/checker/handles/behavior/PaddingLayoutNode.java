package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record PaddingLayoutNode(BehaviorNode<LongType> size) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LongType> sizeResult = size().evaluate(context);
        if (sizeResult instanceof IllegalResult<LongType>) {
            return IllegalResult.LAYOUT;
        }
        if (sizeResult instanceof UnknownResult<LongType>) {
            context.error("layout.padding.nonpositive.size");
            return IllegalResult.LAYOUT;
        }
        List<LongType> size = sizeResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LongType s : size) {
            if (s.value() <= 0) {
                context.error("layout.padding.nonpositive.size");
                return IllegalResult.LAYOUT;
            }
            result.add(new LayoutType.PaddingLayoutType(s, new LongType(1), null));
        }
        return NormalResult.layout(result.build());
    }
}
