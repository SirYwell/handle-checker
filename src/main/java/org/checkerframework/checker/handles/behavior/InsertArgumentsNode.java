package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;

import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record InsertArgumentsNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<IntType> pos,
    List<ClassType> staticArgumentTypes
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        return insertObjects(target(), pos(), staticArgumentTypes(), context, Adapter.SIGNATURE_TYPE_ADAPTER);
    }

    static <T extends Type, N extends BehaviorNode<T>> EvaluationResult<T> insertObjects(
        final N targetNode,
        final BehaviorNode<IntType> posNode,
        final List<ClassType> staticArgumentTypes,
        final EvaluationContext context,
        final Adapter<T> adapter
    ) {
        EvaluationResult<T> targetResult = targetNode.evaluate(context);
        EvaluationResult<IntType> posResult = posNode.evaluate(context);
        if (EvaluationResult.anyIllegal(targetResult, posResult)) {
            return adapter.fail();
        }
        if (EvaluationResult.anyUnknown(targetResult, posResult)) {
            context.error("methodhandles.insert.pos.range");
            return adapter.fail();
        }
        List<T> target = targetResult.toList();
        final int[] pos = posResult.toList().stream().mapToInt(IntType::value).toArray();
        final Types types = context.processingEnv().getTypeUtils();
        final Stream.Builder<T> result = Stream.builder();
        for (final T t : target) {
            final List<ClassType> classTypes = adapter.typeList(t);
            for (final int p : pos) {
                if (p < 0 || p + staticArgumentTypes.size() > classTypes.size()) {
                    context.error("methodhandles.insert.pos.range", p, classTypes.size() - staticArgumentTypes.size());
                    return adapter.fail();
                }
                for (int i = 0; i < staticArgumentTypes.size(); i++) {
                    ClassType actual = staticArgumentTypes.get(i);
                    ClassType expected = classTypes.get(i + p);
                    if (!types.isAssignable(actual.type(), expected.type())) {
                        context.error("methodhandles.insert.type.mismatch", expected, i + p, actual);
                        return adapter.fail();
                    }
                }
                final ArrayList<ClassType> newParams = new ArrayList<>(classTypes);
                newParams.subList(p, p + staticArgumentTypes.size()).clear();
                result.add(adapter.construct(newParams, adapter.type(t)));
            }
        }
        return adapter.normal(result.build());
    }
}
