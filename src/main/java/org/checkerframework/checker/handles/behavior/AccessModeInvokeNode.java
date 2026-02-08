package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/// This node covers all access mode methods
public record AccessModeInvokeNode(BehaviorNode<AccessorType> receiver, VarHandle.AccessMode accessMode,
                                   SignatureType staticSignature)
    implements BehaviorNode<ClassType> {
    @Override
    public void apply(final EvaluationContext context) {
        evaluate(context);
    }

    @Override
    public EvaluationResult<ClassType> evaluate(final EvaluationContext context) {
        final Map<Boolean, List<AccessorType>> receiver;
        switch (receiver().evaluate(context)) {
            case IllegalResult<AccessorType> _ -> {
                return IllegalResult.CLASS;
            }
            case UnknownResult<AccessorType> _ -> {
                context.error("receiver.unknown");
                return IllegalResult.CLASS;
            }
            case NormalResult<AccessorType> v -> receiver = v.values()
                .collect(Collectors.groupingBy(AccessorType::exact));
        }
        final List<SignatureType> exactSig = toSignatures(context, receiver.getOrDefault(true, List.of()));
        final List<SignatureType> inexactSig = toSignatures(context, receiver.getOrDefault(false, List.of()));
        final InvokeExactNode exact = new InvokeExactNode(
            new NormalNode<>(SignatureType.class, exactSig),
            staticSignature().parameterTypes(),
            staticSignature().returnType(),
            true,
            true
        );
        final InvokeNode inexact = new InvokeNode(
            new NormalNode<>(SignatureType.class, inexactSig),
            staticSignature().parameterTypes(),
            staticSignature().returnType()
        );
        if (inexactSig.isEmpty()) {
            return exact.evaluate(context);
        }
        if (exactSig.isEmpty()) {
            return inexact.evaluate(context);
        }
        return exact.evaluate(context).and(inexact.evaluate(context));
    }

    private @NonNull List<SignatureType> toSignatures(final EvaluationContext context,
                                                      final List<AccessorType> accessors) {
        return new AccessModeTypeNode(
            new NormalNode<>(AccessorType.class, accessors),
            List.of(accessMode()),
            true
        )
            .evaluate(context)
            .toList();
    }
}
