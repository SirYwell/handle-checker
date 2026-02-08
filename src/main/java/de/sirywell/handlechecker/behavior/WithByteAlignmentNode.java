package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;

import java.util.List;
import java.util.stream.Stream;

public record WithByteAlignmentNode(
    BehaviorNode<LayoutType> receiver,
    BehaviorNode<LongType> alignment
) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        EvaluationResult<LayoutType> receiverResult = receiver().evaluate(context);
        EvaluationResult<LongType> alignmentResult = alignment().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, alignmentResult)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(receiverResult, alignmentResult)) {
            context.error("layout.alignment.incompatible");
            return IllegalResult.LAYOUT;
        }
        List<LayoutType> receiver = receiverResult.toList();
        List<LongType> alignment = alignmentResult.toList();
        Stream.Builder<LayoutType> result = Stream.builder();
        for (LayoutType layoutType : receiver) {
            for (LongType longType : alignment) {
                if (invalidAlignment(layoutType, longType, context)) {
                    return IllegalResult.LAYOUT;
                }
                result.add(layoutType.withAlignment(longType));
            }
        }
        return NormalResult.layout(result.build());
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
        if (!layoutType.alignmentCompatible(longType.value())) {
            context.error("layout.alignment.incompatible");
            return true;
        }
        return false;
    }
}
