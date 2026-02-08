package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;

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
