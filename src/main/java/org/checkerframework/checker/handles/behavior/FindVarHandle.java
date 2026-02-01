package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record FindVarHandle(ClassNode receiver, StringNode name,
                            ClassNode fieldType) implements AccessorNode {
    @Override
    public Stream<AccessorType> evaluate(EvaluationContext context) {
        List<ClassType> receiver = receiver().evaluate(context).toList();
        List<ClassType> field = fieldType().evaluate(context).toList();
        if (context.failIfAnyUnknown(receiver, field)) {
            return Stream.empty();
        }
        if (NodeSupport.anyNonDeclared(receiver)) {
            context.error("methodhandles.findvarhandle.receiver.not.declared");
            return Stream.empty();
        } else if (NodeSupport.anyVoid(field, context)) {
            context.error("methodhandles.findvarhandle.field.void");
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(
            receiver,
            field,
            (component, f) -> new AccessorType(List.of(component), f, false)
        );
    }
}
