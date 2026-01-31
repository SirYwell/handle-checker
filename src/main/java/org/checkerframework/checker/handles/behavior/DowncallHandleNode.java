package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

import static org.checkerframework.checker.handles.util.CollectionSupport.prepend;

public record DowncallHandleNode(DescriptorNode descriptor, boolean bound) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        // a TOP descriptor is okay, all are valid
        Stream<SignatureType> signatures = descriptor().evaluate(context)
            .map(dt -> dt.resultLayout() instanceof LayoutType.GroupLayoutType
                ? prependSegmentAllocator(ToMethodTypeNode.toMethodType(dt, context), context)
                : ToMethodTypeNode.toMethodType(dt, context)
            );
        if (!bound()) {
            ClassType ms = context.getTypeByName("java.lang.foreign.MemorySegment");
            signatures = signatures
                .map(sig -> new SignatureType(prepend(sig.parameterTypes(), ms), sig.returnType()));
        }
        return signatures;
    }

    private SignatureType prependSegmentAllocator(SignatureType signatureType, EvaluationContext context) {
        ClassType allocator = context.getTypeByName("java.lang.foreign.SegmentAllocator");
        return new SignatureType(prepend(signatureType.parameterTypes(), allocator), signatureType.returnType());
    }
}
