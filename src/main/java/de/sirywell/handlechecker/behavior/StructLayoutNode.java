package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public record StructLayoutNode(List<BehaviorNode<LayoutType>> members) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        List<EvaluationResult<LayoutType>> membersResults = CollectionSupport.map(members(), n -> n.evaluate(context));
        if (EvaluationResult.anyIllegal(membersResults)) {
            return IllegalResult.LAYOUT;
        }
        if (EvaluationResult.anyUnknown(membersResults)) {
            context.error("layout.alignment.mismatch");
            return IllegalResult.LAYOUT;
        }
        List<List<LayoutType>> members = CollectionSupport.map(membersResults, EvaluationResult::toList);
        return collectLayouts(
            List.of(new LayoutType.StructType(List.of(), null, new LongType(1L))),
            new ArrayDeque<>(members),
            context
        );
    }

    private static EvaluationResult<LayoutType> collectLayouts(
        List<LayoutType.StructType> current,
        Queue<List<LayoutType>> toAppend,
        EvaluationContext context
    ) {
        if (toAppend.isEmpty()) {
            return NormalResult.layout(List.<LayoutType>copyOf(current).stream());
        }
        List<LayoutType.StructType> result = new ArrayList<>();
        List<LayoutType> head = toAppend.remove();
        for (LayoutType.StructType structType : current) {
            for (LayoutType h : head) {
                long size = structType.size().value();
                if (size % h.alignment().value() != 0) {
                    context.error("layout.alignment.mismatch");
                    return IllegalResult.LAYOUT;
                }
                LongType alignment = h.alignment().max(structType.alignment());
                ArrayList<LayoutType> members = new ArrayList<>(structType.members());
                members.add(h);
                result.add(new LayoutType.StructType(List.copyOf(members), null, alignment));
            }
        }
        return collectLayouts(result, toAppend, context);
    }
}
