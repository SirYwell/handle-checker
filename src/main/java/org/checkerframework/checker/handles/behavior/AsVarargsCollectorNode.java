package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record AsVarargsCollectorNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<ClassType> arrayType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<ClassType> arrayTypeResult = arrayType().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, arrayTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult<SignatureType>) {
            // missing proof of zero-parameter signature, or last parameter type compatibility
            context.error("methodhandles.asvarargscollector.type");
            return IllegalResult.SIGNATURE;
        }
        if (arrayTypeResult instanceof UnknownResult<ClassType>) {
            // missing proof of absence of non-array types
            context.error("methodhandles.expected.arraytype");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> signature = receiverResult.toList();
        List<ClassType> arrayType = arrayTypeResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType sig : signature) {
            for (ClassType at : arrayType) {
                if (!asVarargsCollector(context, sig, at, result)) {
                    return IllegalResult.SIGNATURE;
                }
            }
        }
        return NormalResult.signature(result.build());
    }

    static boolean asVarargsCollector(EvaluationContext context, SignatureType sig, ClassType at, Stream.Builder<SignatureType> result) {
        List<ClassType> params = sig.parameterTypes();
        if (params.isEmpty()) {
            context.error("methodhandles.asvarargscollector.parameter.count");
            return false;
        }
        if (at.type().getKind() != TypeKind.ARRAY) {
            context.error("methodhandles.expected.arraytype");
            return false;
        }
        if (!context.typeFactory().types.isAssignable(at.type(), params.getLast().type())) {
            context.error("methodhandles.asvarargscollector.type");
            return false;
        }
        params = new ArrayList<>(params);
        params.set(params.size() - 1, at);
        result.add(new SignatureType(params, sig.returnType(), true));
        return true;
    }
}
