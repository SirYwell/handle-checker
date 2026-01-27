package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.StringType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record WithNameNode(LayoutNode receiver, StringNode name) implements LayoutNode {
    @Override
    public Stream<LayoutType> evaluate(EvaluationContext context) {
        List<LayoutType> receiver = receiver().evaluate(context).toList();
        List<StringType> name = name().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver, name)) {
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(receiver, name, LayoutType::withName);
    }
}
