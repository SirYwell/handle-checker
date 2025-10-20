package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record FindStaticSetterNode(ClassNode owner, ClassNode fieldType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<ClassType> fieldTypes = fieldType().evaluate(context).toList();
        if (NodeSupport.anyVoid(owners, context) || NodeSupport.anyVoid(fieldTypes, context)) {
            context.error("methodhandles.findstaticsetter.void");
            return Stream.empty();
        }
        final ClassType voidType = new ClassType(context.voidType());
        Stream.Builder<SignatureType> result = Stream.builder();
        for (final ClassType fieldType : fieldTypes) {
            result.add(new SignatureType(List.of(fieldType), voidType));
        }
        return result.build();
    }
}
