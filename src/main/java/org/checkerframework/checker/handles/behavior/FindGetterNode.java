package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record FindGetterNode(ClassNode owner, ClassNode fieldType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final List<ClassType> owners = owner().evaluate(context).toList();
        final List<ClassType> fieldTypes = fieldType().evaluate(context).toList();
        if (context.failIfAnyUnknown(fieldTypes)) {
            return Stream.empty();
        }
        if (NodeSupport.anyVoid(owners, context) || NodeSupport.anyVoid(fieldTypes, context)) {
            context.error("methodhandles.findgetter.void");
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(
            owners,
            fieldTypes,
            (owner, fieldType) -> new SignatureType(List.of(owner), fieldType)
        );
    }
}
