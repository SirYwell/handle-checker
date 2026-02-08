package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.DescriptorType;
import org.checkerframework.checker.handles.type.LayoutType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.stream.Stream;

import static org.checkerframework.checker.handles.util.CollectionSupport.prepend;

public record DowncallHandleNode(
    BehaviorNode<DescriptorType> descriptor,
    boolean bound
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> descriptorResult = descriptor().evaluate(context);
        if (descriptorResult instanceof IllegalResult<DescriptorType>) {
            return IllegalResult.SIGNATURE;
        }
        if (descriptorResult instanceof UnknownResult<DescriptorType>) {
            // an unknown descriptor is okay, all are valid
            return UnknownResult.SIGNATURE;
        }
        Stream<SignatureType> signatures = descriptorResult
            .toList()
            .stream()
            .map(dt -> dt.resultLayout() instanceof LayoutType.GroupLayoutType
                ? prependSegmentAllocator(ToMethodTypeNode.toMethodType(dt, context), context)
                : ToMethodTypeNode.toMethodType(dt, context)
            );
        if (!bound()) {
            ClassType ms = context.getTypeByName("java.lang.foreign.MemorySegment");
            signatures = signatures
                .map(sig -> new SignatureType(prepend(sig.parameterTypes(), ms), sig.returnType()));
        }
        return NormalResult.signature(signatures);
    }

    private SignatureType prependSegmentAllocator(SignatureType signatureType, EvaluationContext context) {
        ClassType allocator = context.getTypeByName("java.lang.foreign.SegmentAllocator");
        return new SignatureType(prepend(signatureType.parameterTypes(), allocator), signatureType.returnType());
    }
}
