package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/// @param pos `null` indicates asSpreader(Class,int) variant
public record AsSpreaderNode(
    BehaviorNode<SignatureType> receiver,
    @Nullable BehaviorNode<IntType> pos,
    BehaviorNode<ClassType> arrayType,
    BehaviorNode<IntType> arrayLength
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<ClassType> arrayTypeResult = arrayType().evaluate(context);
        EvaluationResult<IntType> arrayLengthResult = arrayLength().evaluate(context);
        EvaluationResult<IntType> posResult = pos() != null ? pos().evaluate(context) : null;
        if (EvaluationResult.anyIllegal(receiverResult, arrayTypeResult, arrayLengthResult)
            || posResult instanceof IllegalResult) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            // Conservatively assume that the array length is incompatible with a possible receiver.
            context.error("methodhandle.asspreader.length.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        if (arrayTypeResult instanceof UnknownResult<ClassType>) {
            // missing proof for absence of non-array types
            context.error("methodhandles.expected.arraytype");
            return IllegalResult.SIGNATURE;
        }
        if (arrayLengthResult instanceof UnknownResult<IntType>) {
            // missing proof of in bounds
            context.error("methodhandle.asspreader.length.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        if (posResult instanceof UnknownResult<IntType>) {
            // missing proof of in bounds
            context.error("methodhandle.asspreader.pos.outofbounds");
            return IllegalResult.SIGNATURE;
        }

        // now it's safe to extract from the results
        List<SignatureType> receiver = receiverResult.toList();
        List<ClassType> arrayType = arrayTypeResult.toList();
        List<IntType> arrayLength = arrayLengthResult.toList();
        List<IntType> pos = posResult == null ? null : posResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType rec : receiver) {
            for (IntType l : arrayLength) {
                List<IntType> ps;
                if (pos == null) {
                    ps = List.of(new IntType(rec.parameterTypes().size() - l.value()));
                } else {
                    ps = pos;
                }
                for (IntType p : ps) {
                    if (p.value() < 0 || p.value() > rec.parameterTypes().size()) {
                        context.error("methodhandle.asspreader.pos.outofbounds");
                        return IllegalResult.SIGNATURE;
                    }
                    for (ClassType at : arrayType) {
                        if (at.type().getKind() != TypeKind.ARRAY) {
                            context.error("methodhandles.expected.arraytype");
                            return IllegalResult.SIGNATURE;
                        }
                        ClassType component = new ClassType(((ArrayType) at.type()).getComponentType());
                        List<ClassType> params = new ArrayList<>(rec.parameterTypes());
                        List<ClassType> affected = params.subList(p.value(), p.value() + l.value());
                        for (ClassType current : affected) {
                            if (!context.processingEnv().getTypeUtils().isAssignable(current.type(), component.type())) {
                                context.error("methodhandles.asspreader.type");
                                return IllegalResult.SIGNATURE;
                            }
                        }
                        affected.clear();
                        params.add(p.value(), at);
                        result.add(new SignatureType(params, rec.returnType()));
                    }
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
