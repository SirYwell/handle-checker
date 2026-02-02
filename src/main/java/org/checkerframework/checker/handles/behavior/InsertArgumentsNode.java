package org.checkerframework.checker.handles.behavior;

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

public record InsertArgumentsNode(SignatureNode target, IntNode pos, List<ClassType> staticArgumentTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return insertObjects(target(), pos(), staticArgumentTypes(), context, Adapter.SIGNATURE_TYPE_ADAPTER);
    }

    static <T extends Type, N extends BehaviorNode<T>> Stream<T> insertObjects(
        final N targetNode,
        final IntNode posNode,
        final List<ClassType> staticArgumentTypes,
        final EvaluationContext context,
        final Adapter<T> adapter
    ) {
        final T[] target = targetNode.evaluate(context).toArray(adapter::array);
        final int[] pos = posNode.evaluate(context).mapToInt(IntType::value).toArray();
        if (target.length == 0 || pos.length == 0) {
            context.error("unknown.input");
            return Stream.empty();
        }
        final Types types = context.processingEnv().getTypeUtils();
        final Stream.Builder<T> result = Stream.builder();
        for (final T t : target) {
            final List<ClassType> classTypes = adapter.typeList(t);
            for (final int p : pos) {
                if (p < 0 || p + staticArgumentTypes.size() > classTypes.size()) {
                    context.error("methodhandles.insert.pos.range", p, classTypes.size() - staticArgumentTypes.size());
                    return Stream.empty();
                }
                for (int i = 0; i < staticArgumentTypes.size(); i++) {
                    ClassType actual = staticArgumentTypes.get(i);
                    ClassType expected = classTypes.get(i + p);
                    if (!types.isAssignable(actual.type(), expected.type())) {
                        context.error("methodhandles.insert.type.mismatch", expected, i + p, actual);
                        return Stream.empty();
                    }
                }
                final ArrayList<ClassType> newParams = new ArrayList<>(classTypes);
                newParams.subList(p, p + staticArgumentTypes.size()).clear();
                result.add(adapter.construct(newParams, adapter.type(t)));
            }
        }
        return result.build();
    }
}
