package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;

import javax.lang.model.util.Types;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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
            List<T> target = target().evaluate(context).toList();
            List<T> newType = newType().evaluate(context).toList();
            List<List<IntType>> reorder = permutation().stream().map(n -> n.evaluate(context).toList()).toList();
            if (context.failIfAnyEmpty(target, newType) || context.failIfAnyEmpty(reorder.toArray(List[]::new))) {
                return Stream.empty();
            }
            Types types = context.typeFactory().types;
            for (T t : target) {
                List<ClassType> outgoingParams = adapter().typeList(t);
                if (reorder.size() != outgoingParams.size()) {
                    context.error("methodhandles.permute.reorder.size.mismatch");
                    return Stream.empty();
                }
                for (T n : newType) {
                    if (!adapter().type(t).isSameType(adapter().type(n), types)) {
                        context.error("methodhandles.permute.return.type");
                        return Stream.empty();
                    }
                    List<ClassType> newTypeParams = adapter().typeList(n);
                    for (int outgoing = 0; outgoing < reorder.size(); outgoing++) {
                        for (IntType incoming : reorder.get(outgoing)) {
                            if (incoming.value() < 0 || incoming.value() >= newTypeParams.size()) {
                                context.error("methodhandles.permute.incoming.bounds");
                                return Stream.empty();
                            }
                            if (!outgoingParams.get(outgoing).isSameType(newTypeParams.get(incoming.value()), types)) {
                                context.error("methodhandles.permute.type.mismatch");
                                return Stream.empty();
                            }
                        }
                    }
                }
            }
            return newType().evaluate(context);
        }
    }
}
