package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

import java.util.List;
import java.util.stream.Stream;

public record FindVarHandle(ClassNode receiver, StringNode name,
                            ClassNode fieldType) implements AccessorNode {
    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        List<ClassType> receiver = receiver().evaluate(context).toList();
        List<ClassType> field = fieldType().evaluate(context).toList();
        if (NodeSupport.anyNonDeclared(receiver, context)) {
            context.error("methodhandles.findvarhandle.receiver.not.declared");
            return Stream.empty();
        } else if (NodeSupport.anyVoid(field, context)) {
            context.error("methodhandles.findvarhandle.field.void");
            return Stream.empty();
        }
        Stream.Builder<AccessorType> result = Stream.builder();
        for (ClassType component : receiver) {
            for (ClassType f : field) {
                result.add(new AccessorType(List.of(component), f, false));
            }
        }
        return result.build();
    }
}
