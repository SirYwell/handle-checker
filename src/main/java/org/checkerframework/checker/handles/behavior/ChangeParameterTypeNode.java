package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record ChangeParameterTypeNode(SignatureNode receiver, IntNode index, ClassNode newType)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        if (anyVoid(List.of(newType()), context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        return receiver.evaluate(context)
            .flatMap(sigType -> changeParameterType(sigType, context));
    }

    private Stream<SignatureType> changeParameterType(final SignatureType sigType, final EvaluationContext context) {
        return index().evaluate(context)
            .flatMap(index -> {
                if (sigType.parameterTypes().size() <= index.value() || index.value() < 0) {
                    context.checker().reportError(context.tree(), "methodtype.parameter.index", index.value());
                    return Stream.empty();
                }
                final ArrayList<ClassType> params = new ArrayList<>(sigType.parameterTypes());
                return newType().evaluate(context).map(type -> {
                    params.set(index.value(), type);
                    return new SignatureType(List.copyOf(params), sigType.returnType());
                });
            });
    }
}
