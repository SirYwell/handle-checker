package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.javacutil.TypesUtils;

public record ConstantNode(ClassNode classNode, ClassType staticObjectType) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(EvaluationContext context) {
        final Types typeUtils = context.processingEnv().getTypeUtils();
        if (classNode().evaluate(context)
                .anyMatch(ct -> !typeUtils.isAssignable(staticObjectType().type(), ct.type()))) {
            context.checker().reportError(context.tree(), "methodhandles.constant.incompatible");
            return Stream.empty();
        }
        return classNode().evaluate(context).map(ct -> new SignatureType(List.of(), ct));
    }
}
