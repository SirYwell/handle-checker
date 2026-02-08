package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.IntType;
import de.sirywell.handlechecker.type.SignatureType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static de.sirywell.handlechecker.behavior.NodeSupport.anyVoid;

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
