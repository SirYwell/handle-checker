package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.IllegalResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.behavior.result.UnknownResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record ChangeParameterTypeNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<IntType> index,
    BehaviorNode<ClassType> newType
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        EvaluationResult<SignatureType> receiverResult = receiver().evaluate(context);
        EvaluationResult<IntType> indexResult = index().evaluate(context);
        EvaluationResult<ClassType> newTypeResult = newType().evaluate(context);
        if (EvaluationResult.anyIllegal(receiverResult, indexResult, newTypeResult)) {
            return IllegalResult.SIGNATURE;
        }
        if (receiverResult instanceof UnknownResult || indexResult instanceof UnknownResult) {
            // no proof of index being valid for receiver
            context.error("methodtype.changeparameter.index.outofbounds");
            return IllegalResult.SIGNATURE;
        }
        if (newTypeResult instanceof UnknownResult<ClassType>) {
            // no proof of non-void type
            context.error("methodtype.changeparameter.void");
            return IllegalResult.SIGNATURE;
        }
        List<SignatureType> receiver = receiverResult.toList();
        List<IntType> index = indexResult.toList();
        List<ClassType> newType = newTypeResult.toList();
        if (anyVoid(newType, context)) {
            context.error("methodtype.changeparameter.void");
            return IllegalResult.SIGNATURE;
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType sigType : receiver) {
            for (IntType idx : index) {
                if (sigType.parameterTypes().size() <= idx.value() || idx.value() < 0) {
                    context.error("methodtype.parameter.index", idx.value());
                    return IllegalResult.SIGNATURE;
                }
                final ArrayList<ClassType> params = new ArrayList<>(sigType.parameterTypes());
                for (ClassType nt : newType) {
                    params.set(idx.value(), nt);
                    result.add(new SignatureType(List.copyOf(params), sigType.returnType()));
                }
            }
        }
        return NormalResult.signature(result.build());
    }
}
