package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

import static org.checkerframework.checker.handles.util.CollectionSupport.prepend;

public record DowncallHandleNode(DescriptorNode descriptor, boolean bound) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        Stream<SignatureType> signatures = new ToMethodTypeNode(descriptor()).evaluate(context);
        if (!bound()) {
            ClassType ms = context.getTypeByName("java.lang.foreign.MemorySegment");
            signatures = signatures
                .map(sig -> new SignatureType(prepend(sig.parameterTypes(), ms), sig.returnType()));
        }
        return signatures;
    }
}
