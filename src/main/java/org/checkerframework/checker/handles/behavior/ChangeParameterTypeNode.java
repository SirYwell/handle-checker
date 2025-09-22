package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record ChangeParameterTypeNode(SignatureNode receiver, IntNode index, ClassNode newType)
    implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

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
