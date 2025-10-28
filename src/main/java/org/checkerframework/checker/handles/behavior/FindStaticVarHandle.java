package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;

import java.util.List;
import java.util.stream.Stream;

public record FindStaticVarHandle(ClassNode receiver, StringNode name,
                                  ClassNode fieldType) implements AccessorNode {
    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        List<ClassType> receiver = receiver().evaluate(context).toList();
        List<ClassType> field = fieldType().evaluate(context).toList();
        if (NodeSupport.anyNonDeclared(receiver, context)) {
            context.error("methodhandles.findstaticvarhandle.receiver.not.declared");
            return Stream.empty();
        } else if (NodeSupport.anyVoid(field, context)) {
            context.error("methodhandles.findstaticvarhandle.field.void");
            return Stream.empty();
        }
        return field.stream().map(ct -> new AccessorType(List.of(), ct, false));
    }
}
