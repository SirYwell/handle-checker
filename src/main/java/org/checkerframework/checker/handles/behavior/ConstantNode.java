package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.util.Types;
import java.util.List;
import java.util.stream.Stream;

public record ConstantNode(ClassNode classNode, ClassType staticObjectType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        final Types typeUtils = context.processingEnv().getTypeUtils();
        List<ClassType> type = classNode().evaluate(context).toList();
        if (context.failIfAnyUnknown(type)) {
            return Stream.empty();
        }
        if (CollectionSupport.any(type,
                ct -> !typeUtils.isAssignable(staticObjectType().type(), ct.type()))) {
            context.checker().reportError(context.tree(), "methodhandles.constant.incompatible");
            return Stream.empty();
        }
        return CollectionSupport.mapToStream(type, ct -> new SignatureType(List.of(), ct));
    }
}
