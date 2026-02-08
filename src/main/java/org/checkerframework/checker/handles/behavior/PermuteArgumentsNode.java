package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.util.Types;
import java.util.List;

public record PermuteArgumentsNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<SignatureType> newType,
    List<BehaviorNode<IntType>> permutation
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        return new PermuteClassTypesEvaluator<>(target(), newType(), permutation(), Adapter.SIGNATURE_TYPE_ADAPTER)
            .evaluate(context);
    }

    record PermuteClassTypesEvaluator<T extends Type>(
        BehaviorNode<T> target,
        BehaviorNode<T> newType,
        List<BehaviorNode<IntType>> permutation,
        Adapter<T> adapter
    ) {

        EvaluationResult<T> evaluate(final EvaluationContext context) {
            EvaluationResult<T> targetResult = target().evaluate(context);
            EvaluationResult<T> newTypeResult = newType().evaluate(context);
            List<EvaluationResult<IntType>> reorderResults = CollectionSupport.map(permutation(), n -> n.evaluate(context));
            if (EvaluationResult.anyIllegal(targetResult, newTypeResult)
                || EvaluationResult.anyIllegal(reorderResults)) {
                return adapter().fail();
            }
            if (EvaluationResult.anyUnknown(targetResult, newTypeResult)
                || EvaluationResult.anyUnknown(reorderResults)) {
                context.error("methodhandles.permute.type.mismatch");
                return adapter().fail();
            }
            List<T> target = targetResult.toList();
            List<T> newType = newTypeResult.toList();
            List<List<IntType>> reorder = CollectionSupport.map(reorderResults, EvaluationResult::toList);
            Types types = context.typeFactory().types;
            for (T t : target) {
                List<ClassType> outgoingParams = adapter().typeList(t);
                if (reorder.size() != outgoingParams.size()) {
                    context.error("methodhandles.permute.reorder.size.mismatch");
                    return adapter().fail();
                }
                for (T n : newType) {
                    if (!adapter().type(t).isSameType(adapter().type(n), types)) {
                        context.error("methodhandles.permute.return.type");
                        return adapter().fail();
                    }
                    List<ClassType> newTypeParams = adapter().typeList(n);
                    for (int outgoing = 0; outgoing < reorder.size(); outgoing++) {
                        for (IntType incoming : reorder.get(outgoing)) {
                            if (incoming.value() < 0 || incoming.value() >= newTypeParams.size()) {
                                context.error("methodhandles.permute.incoming.bounds");
                                return adapter().fail();
                            }
                            if (!outgoingParams.get(outgoing).isSameType(newTypeParams.get(incoming.value()), types)) {
                                context.error("methodhandles.permute.type.mismatch");
                                return adapter().fail();
                            }
                        }
                    }
                }
            }
            return newType().evaluate(context);
        }
    }
}
