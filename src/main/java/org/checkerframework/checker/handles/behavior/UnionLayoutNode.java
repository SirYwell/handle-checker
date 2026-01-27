package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Stream;

public record UnionLayoutNode(List<LayoutNode> members) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        return collectLayouts(
            List.of(new LayoutType.UnionType(List.of(), null, new LongType(1L))),
            new ArrayDeque<>(members()),
            context
        ).stream();
    }

    private static List<LayoutType> collectLayouts(List<LayoutType.UnionType> current, Queue<LayoutNode> toAppend, EvaluationContext context) {
        if (toAppend.isEmpty()) {
            return List.copyOf(current);
        }
        List<LayoutType.UnionType> result = new ArrayList<>();
        List<LayoutType> head = toAppend.remove().evaluate(context).toList();
        if (context.failIfAnyEmpty(head)) {
            return List.of();
        }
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
