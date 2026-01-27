package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.stream.Stream;

public record ChangeReturnTypeNode(SignatureNode signatureNode, ClassNode newReturnType) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = signatureNode().evaluate(context).toList();
        List<ClassType> newReturnType = newReturnType().evaluate(context).toList();
        if (context.failIfAnyEmpty(receiver, newReturnType)) {
            return Stream.empty();
        }
        return CollectionSupport.crossProduct(
            receiver,
            newReturnType,
            (sig, type) -> new SignatureType(sig.parameterTypes(), type)
        );
    }
}
