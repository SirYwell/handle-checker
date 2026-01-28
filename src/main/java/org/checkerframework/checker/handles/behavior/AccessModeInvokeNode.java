package org.checkerframework.checker.handles.behavior;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.HandleAnnotatedTypeFactory;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.NonNull;

public record AccessModeInvokeNode(AccessorNode receiver, VarHandle.AccessMode accessMode,
                                   SignatureType staticSignature)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public Stream<ClassType> evaluate(final EvaluationContext context) {
        final Map<Boolean, List<AccessorType>> receiver = receiver().evaluate(context)
            .collect(Collectors.groupingBy(AccessorType::exact));
        final List<SignatureType> exactSig = toSignatures(context, receiver.getOrDefault(true, List.of()));
        final List<SignatureType> inexactSig = toSignatures(context, receiver.getOrDefault(false, List.of()));
        final InvokeExactNode exact = new InvokeExactNode(
            new DirectSignatureNode(exactSig),
            staticSignature().parameterTypes(),
            staticSignature().returnType(),
            true,
            true
        );
        final InvokeNode inexact = new InvokeNode(
            new DirectSignatureNode(inexactSig),
            staticSignature().parameterTypes(),
            staticSignature().returnType()
        );
        if (inexactSig.isEmpty()) {
            return exact.evaluate(context);
        }
        if (exactSig.isEmpty()) {
            return inexact.evaluate(context);
        }
        return Stream.concat(
            exact.evaluate(context),
            inexact.evaluate(context)
        );
    }

    private @NonNull List<SignatureType> toSignatures(final EvaluationContext context,
                                                      final List<AccessorType> accessors) {
        return new AccessModeTypeNode(
            new DirectAccessorNode(accessors),
            List.of(accessMode()),
            true
        )
            .evaluate(context)
            .toList();
    }
}
