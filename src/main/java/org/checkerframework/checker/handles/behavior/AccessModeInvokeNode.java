package org.checkerframework.checker.handles.behavior;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record AccessModeInvokeNode(AccessorNode receiver, VarHandle.AccessMode accessMode,
                                   SignatureType staticSignature)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        final List<SignatureType> signatures = new AccessModeTypeNode(receiver(), List.of(accessMode()))
            .evaluate(context)
            .toList();
        return new InvokeExactNode(
            new DirectSignatureNode(signatures),
            staticSignature().parameterTypes(),
            staticSignature().returnType(),
            true
        ).evaluate(context);
    }
}
