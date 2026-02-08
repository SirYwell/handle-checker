package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.DescriptorType;
import de.sirywell.handlechecker.type.LayoutType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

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
