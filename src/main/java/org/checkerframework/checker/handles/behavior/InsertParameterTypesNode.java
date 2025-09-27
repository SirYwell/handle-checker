package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record InsertParameterTypesNode(SignatureNode receiver, IntNode index, List<ClassNode> insertedTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        if (anyVoid(insertedTypes(), context)) {
            context.checker().reportError(context.tree(), "methodtype.parameter.void");
            return Stream.empty();
        }
        return receiver.evaluate(context)
            .flatMap(sigType -> changeParameterType(sigType, context));
    }

    private Stream<SignatureType> changeParameterType(final SignatureType sigType, final EvaluationContext context) {
        return index().evaluate(context)
            .flatMap(index -> {
                if (sigType.parameterTypes().size() < index.value() || index.value() < 0) {
                    context.checker().reportError(context.tree(), "methodtype.parameter.index", index.value());
                    return Stream.empty();
                }
                final SignatureType leading =
                    new SignatureType(sigType.parameterTypes().subList(0, index.value()), sigType.returnType());
                List<ClassType> trailing = sigType.parameterTypes().subList(index.value(), sigType.parameterTypes().size());
                return new AppendParameterTypesNode(new DirectSignatureNode(List.of(leading)), insertedTypes()).evaluate(context)
                    .map(appended -> {
                        for (final ClassType classType : trailing) {
                            appended = appended.appendParameterType(classType);
                        }
                        return appended;
                    });
            });
    }
}
