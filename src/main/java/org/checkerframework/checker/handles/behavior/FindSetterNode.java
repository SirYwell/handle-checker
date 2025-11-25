package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.List;
import java.util.stream.Stream;

public record FindSetterNode(ClassNode owner, ClassNode fieldType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<ClassType> fieldTypes = fieldType().evaluate(context).toList();
        if (NodeSupport.anyVoid(owners, context) || NodeSupport.anyVoid(fieldTypes, context)) {
            context.error("methodhandles.findsetter.void");
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        final ClassType voidType = new ClassType(context.voidType());
        for (final ClassType owner : owners) {
            for (final ClassType fieldType : fieldTypes) {
                result.add(new SignatureType(List.of(owner, fieldType), voidType));
            }
        }
        return result.build();
    }
}
