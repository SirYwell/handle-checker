package org.checkerframework.checker.handles.behavior;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;

public record ToMethodHandleNode(AccessorNode receiver, List<VarHandle.AccessMode> accessModes)
    implements SignatureNode {
    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return new AccessModeTypeNode(receiver(), accessModes()).evaluate(context);
    }
}
