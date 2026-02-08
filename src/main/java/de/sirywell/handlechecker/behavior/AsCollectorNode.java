package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static de.sirywell.handlechecker.behavior.ArrayConstructorNode.hasNonArrayType;
import static de.sirywell.handlechecker.behavior.ArrayElementGetterNode.componentType;

/// @param pos `null` indicates asCollector(Class,int) variant
public record AsCollectorNode(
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
            || (posResult instanceof IllegalResult<IntType>)) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            // missing proof of trailing parameter being an array
            context.error("methodhandle.ascollector.trailing.array");
            return IllegalResult.SIGNATURE;
        }
        if (arrayTypeResult instanceof UnknownResult<ClassType>) {
            // missing proof of array type actually being an array
            context.error("methodhandles.expected.arraytype");
            return IllegalResult.SIGNATURE;
        }
        if (arrayLengthResult instanceof UnknownResult<IntType>) {
            // missing proof of length being non-negative
            context.error("methodhandle.ascollector.length.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        if (posResult instanceof UnknownResult<?>) {
            // missing proof of pos being non-negative
            context.error("methodhandle.ascollector.pos.outofbounds");
            return IllegalResult.SIGNATURE;
        }

        // now it's safe to extract values
        List<SignatureType> receiver = receiverResult.toList();
        List<ClassType> arrayType = arrayTypeResult.toList();
        List<IntType> arrayLength = arrayLengthResult.toList();
        List<IntType> pos = posResult == null ? null : posResult.toList();
        if (hasNonArrayType(context, arrayType)) {
            return IllegalResult.SIGNATURE;
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType rec : receiver) {
            List<IntType> ps;
            if (pos == null) {
                ps = List.of(new IntType(rec.parameterTypes().size() - 1));
            } else {
                ps = pos;
            }
            for (IntType p : ps) {
                if (p.value() < 0 || p.value() >= rec.parameterTypes().size()) {
                    context.error("methodhandle.ascollector.pos.outofbounds");
                    return IllegalResult.SIGNATURE;
                }
                for (IntType l : arrayLength) {
                    if (l.value() < 0) {
                        context.error("methodhandle.ascollector.length.outofbounds");
                        return IllegalResult.SIGNATURE;
                    }
                    for (ClassType at : arrayType) {
                        ClassType component = componentType(at);
                        List<ClassType> params = new ArrayList<>(rec.parameterTypes());
                        ClassType current = params.remove(p.value());
                        if (!context.processingEnv().getTypeUtils().isAssignable(at.type(), current.type())) {
                            context.error("methodhandle.ascollector.type.incompatible");
                            return IllegalResult.SIGNATURE;
                        }
                        params.addAll(p.value(), Collections.nCopies(l.value(), component));
                        result.add(new SignatureType(params, rec.returnType()));
                    }
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
