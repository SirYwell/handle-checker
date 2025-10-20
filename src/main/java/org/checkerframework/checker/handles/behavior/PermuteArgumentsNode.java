package org.checkerframework.checker.handles.behavior;

import java.util.List;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;

public record PermuteArgumentsNode(SignatureNode target, SignatureNode newType, List<IntNode> permutation)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return new PermuteClassTypesEvaluator<>(target(), newType(), permutation(), Adapter.SIGNATURE_TYPE_ADAPTER)
            .evaluate(context);
    }

    record PermuteClassTypesEvaluator<T extends Type, N extends BehaviorNode<T>>(N target, N newType,
                                                                                 List<IntNode> permutation,
                                                                                 Adapter<T> adapter) {

        Stream<T> evaluate(final EvaluationContext context) {
            // TODO actually check if permutation is valid
            return newType().evaluate(context);
        }
    }
}
