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
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.List;

public record ToMethodTypeNode(BehaviorNode<DescriptorType> receiver) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<DescriptorType> receiverResult = receiver().evaluate(context);
        if (receiverResult instanceof IllegalResult<DescriptorType>) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<DescriptorType>) {
            // overapproximate
            return UnknownResult.SIGNATURE;
        }
        List<DescriptorType> receiver = receiverResult.toList();
        // each descriptor produces a method type, so we are fine with a TOP receiver
        return NormalResult.signature(
            CollectionSupport.mapToStream(receiver, dt -> toMethodType(dt, context))
        );
    }

    static SignatureType toMethodType(DescriptorType descriptor, EvaluationContext context) {
        ClassType ret = carrier(descriptor.resultLayout(), context);
        List<ClassType> params = descriptor.argumentLayouts().stream().map(l -> carrier(l, context)).toList();
        return new SignatureType(params, ret);
    }

    static ClassType carrier(LayoutType layout, EvaluationContext context) {
        return switch (layout) {
            case null -> new ClassType(context.voidType());
            case LayoutType.PaddingLayoutType _ ->
                throw new IllegalArgumentException("padding layout not allowed in function descriptor");
            case LayoutType.SequenceType _, LayoutType.StructType _, LayoutType.UnionType _,
                 LayoutType.AddressLayoutType _ -> context.getTypeByName("java.lang.foreign.MemorySegment");
            case LayoutType.NormalValueLayoutType(var kind, _, _) -> switch (kind) {
                case BOOLEAN -> new ClassType(context.booleanType());
                case BYTE -> new ClassType(context.primitiveType(TypeKind.BYTE));
                case SHORT -> new ClassType(context.primitiveType(TypeKind.SHORT));
                case CHAR -> new ClassType(context.primitiveType(TypeKind.CHAR));
                case INT -> new ClassType(context.primitiveType(TypeKind.INT));
                case LONG -> new ClassType(context.primitiveType(TypeKind.LONG));
                case FLOAT -> new ClassType(context.primitiveType(TypeKind.FLOAT));
                case DOUBLE -> new ClassType(context.primitiveType(TypeKind.DOUBLE));
            };
        };
    }
}
