package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.LongType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public record UnionLayoutNode(List<BehaviorNode<LayoutType>> members) implements BehaviorNode<LayoutType> {
    @Override
    public EvaluationResult<LayoutType> evaluate(EvaluationContext context) {
        return collectLayouts(
            List.of(new LayoutType.UnionType(List.of(), null, new LongType(1L))),
            new ArrayDeque<>(members()),
            context
        );
    }

    private static EvaluationResult<LayoutType> collectLayouts(
        List<LayoutType.UnionType> current,
        Queue<BehaviorNode<LayoutType>> toAppend,
        EvaluationContext context
    ) {
        if (toAppend.isEmpty()) {
            return NormalResult.layout(List.<LayoutType>copyOf(current).stream());
        }
        List<LayoutType.UnionType> result = new ArrayList<>();
        EvaluationResult<LayoutType> nextMemberResult = toAppend.remove().evaluate(context);
        if (!(nextMemberResult instanceof NormalResult<LayoutType>)) {
            // unknown results in unknown
            return nextMemberResult;
        }
        List<LayoutType> head = nextMemberResult.toList();
        for (LayoutType.UnionType structType : current) {
            for (LayoutType h : head) {
                LongType alignment = h.alignment().max(structType.alignment());
                ArrayList<LayoutType> members = new ArrayList<>(structType.members());
                members.add(h);
                result.add(new LayoutType.UnionType(List.copyOf(members), null, alignment));
            }
        }
        return collectLayouts(result, toAppend, context);
    }
}
