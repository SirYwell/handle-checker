package de.sirywell.handlechecker.behavior;

import de.sirywell.handlechecker.behavior.result.EvaluationResult;
import de.sirywell.handlechecker.behavior.result.IllegalResult;
import de.sirywell.handlechecker.behavior.result.NormalResult;
import de.sirywell.handlechecker.behavior.result.UnknownResult;
import de.sirywell.handlechecker.context.EvaluationContext;
import de.sirywell.handlechecker.type.ClassType;
import de.sirywell.handlechecker.type.SignatureType;
import de.sirywell.handlechecker.util.CollectionSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import static de.sirywell.handlechecker.behavior.NodeSupport.anyVoid;

public record AppendParameterTypesNode(
    BehaviorNode<SignatureType> receiver,
    List<BehaviorNode<ClassType>> parameterTypes
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        List<EvaluationResult<ClassType>> parameterTypesResults = CollectionSupport.map(
            parameterTypes(),
            node -> node.evaluate(context)
        );
        List<List<ClassType>> parameterTypes = new ArrayList<>();
        for (EvaluationResult<ClassType> parameterTypesResult : parameterTypesResults) {
            switch (parameterTypesResult) {
                case IllegalResult<ClassType> _ -> {
                    return IllegalResult.SIGNATURE;
                }
                case NormalResult<ClassType> v -> {
                    List<ClassType> list = v.toList();
                    if (anyVoid(list, context)) {
                        context.error("methodtype.parameter.void");
                        return IllegalResult.SIGNATURE;
                    }
                    parameterTypes.add(list);
                }
                case UnknownResult<ClassType> _ -> {
                    // no proof of absence of void
                    context.error("methodtype.parameter.void");
                    return IllegalResult.SIGNATURE;
                }
            }
        }
        EvaluationResult<SignatureType> r = receiver().evaluate(context);
        List<SignatureType> receiver;
        switch (r) {
            case IllegalResult<SignatureType> _ -> {
                return IllegalResult.SIGNATURE;
            }
            case NormalResult<SignatureType> v -> receiver = v.toList();
            case UnknownResult<SignatureType> _ -> {
                // appending a valid type to any type is fine for us
                return UnknownResult.SIGNATURE;
            }
        }
        var stream = new AppendClassTypeEvaluator<>(parameterTypes, SignatureType::appendParameterType)
            .evaluate(receiver)
            .stream();
        return NormalResult.signature(stream);
    }


    record AppendClassTypeEvaluator<T>(List<List<ClassType>> parameterTypes, BiFunction<T, ClassType, T> appender) {

        List<T> evaluate(List<T> partial) {
            for (List<ClassType> parameterType : parameterTypes()) {
                partial = CollectionSupport.crossProduct(
                    partial,
                    parameterType,
                    (signature, paramT) -> appender().apply(signature, paramT)
                ).toList();
            }
            return partial;
        }
    }
}
