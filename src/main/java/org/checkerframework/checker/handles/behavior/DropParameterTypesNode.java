package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record DropParameterTypesNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<IntType> start,
    BehaviorNode<IntType> end
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<IntType> startResult = start().evaluate(context);
        EvaluationResult<IntType> endResult = end().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, startResult, endResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (EvaluationResult.anyUnknown(receiverResult, startResult, endResult)) {
            // no proof of being in range
            // (in theory, a trivial drop of 0 parameters at position 0 is fine, but that is no useful construct)
            context.error("methodtype.parameter.index.outofbounds");
            return IllegalResult.SIGNATURE;
        }

        List<SignatureType> receiver = receiverResult.toList();
        List<IntType> start = startResult.toList();
        List<IntType> end = endResult.toList();
        Stream.Builder<SignatureType> result = Stream.builder();

        for (SignatureType r : receiver) {
            for (IntType s : start) {
                for (IntType e : end) {
                    if (s.value() < 0 || e.value() < s.value() || r.parameterTypes().size() < e.value()) {
                        context.error("methodtype.parameter.index.outofbounds");
                        return IllegalResult.SIGNATURE;
                    }
                    result.add(dropInRange(r, s, e));
                }
            }
        }
        return NormalResult.signature(result.build());
    }

    private SignatureType dropInRange(SignatureType s, IntType start, IntType end) {
        ArrayList<ClassType> newParams = new ArrayList<>(s.parameterTypes());
        newParams.subList(start.value(), end.value()).clear();
        return new SignatureType(newParams, s.returnType());
    }
}
