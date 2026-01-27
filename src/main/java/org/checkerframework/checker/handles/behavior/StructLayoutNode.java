package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.LongType;

import java.lang.foreign.StructLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.function.Function;
import java.util.stream.Stream;

public record StructLayoutNode(List<LayoutNode> members) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        return collectLayouts(
            List.of(new LayoutType.StructType(List.of(), null, new LongType(1L))),
            new ArrayDeque<>(members()),
            context
        ).stream();
    }

    private static List<LayoutType> collectLayouts(List<LayoutType.StructType> current, Queue<LayoutNode> toAppend, EvaluationContext context) {
        if (toAppend.isEmpty()) {
            return List.copyOf(current);
        }
        List<LayoutType.StructType> result = new ArrayList<>();
        List<LayoutType> head = toAppend.remove().evaluate(context).toList();
        if (context.failIfAnyEmpty(head)) {
            return List.of();
        }
        for (LayoutType.StructType structType : current) {
            for (LayoutType h : head) {
                long size = structType.size().value();
                if (size % h.alignment().value() != 0) {
                    context.error("layout.alignment.mismatch");
                    return List.of();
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
