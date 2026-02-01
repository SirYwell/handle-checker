package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FilterArgumentsNode(SignatureNode target, IntNode pos, List<@Nullable SignatureNode> filters)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        return new FilterClassTypeEvaluator<>(target(), pos(), filters(), Adapter.SIGNATURE_TYPE_ADAPTER)
            .evaluate(true, context);
    }

    record FilterClassTypeEvaluator<T extends Type, N extends BehaviorNode<T>>(N target, IntNode pos,
                                                                               List<@Nullable SignatureNode> filters,
                                                                               Adapter<T> adapter) {

        Stream<T> evaluate(final boolean allowNull, final EvaluationContext context) {
            List<@Nullable List<SignatureType>> filterTypes = new ArrayList<>();
            for (final SignatureNode filter : filters()) {
                if (filter == null) {
                    if (!allowNull) {
                        context.error("methodhandles.filter.null");
                        return Stream.empty();
                    }
                    filterTypes.add(null);
                    continue;
                }
                var signature = filter.evaluate(context).toList();
                if (context.failIfAnyUnknown(signature)) {
                    return Stream.empty();
                }
                List<SignatureType> types = new ArrayList<>();
                for (final SignatureType signatureType : signature) {
                    if (signatureType.parameterTypes().size() != 1) {
                        context.error("methodhandles.filterarguments.parameter.count");
                        return Stream.empty();
                    }
                    if (signatureType.returnType().type().getKind() == TypeKind.VOID) {
                        context.error("methodhandles.filterarguments.return.void");
                        return Stream.empty();
                    }
                    types.add(signatureType);
                }
                filterTypes.add(types);
            }
            final T[] array = target().evaluate(context).toArray(adapter()::array);
            final int[] pos = pos().evaluate(context).mapToInt(IntType::value).toArray();
            if (pos.length == 0 || array.length == 0) {
                context.error("unknown.input");
                return Stream.empty();
            }
            List<T> result = new ArrayList<>();
            final Types types = context.processingEnv().getTypeUtils();
            for (final T sigLike : array) {
                for (int p : pos) {
                    final List<ClassType> parameterTypes = adapter().typeList(sigLike);
                    if (p < 0 || p > parameterTypes.size()) { // p >= is valid for empty filter list
                        context.error("methodhandles.filterarguments.pos.range");
                        return Stream.empty();
                    }
                    List<List<ClassType>> all = new ArrayList<>();
                    all.add(new ArrayList<>(parameterTypes));
                    for (final List<SignatureType> filter : filterTypes) {
                        List<List<ClassType>> newAll = new ArrayList<>();
                        for (final List<ClassType> prevTypes : all) {
                            if (prevTypes.size() <= p) {
                                context.error("methodhandles.filterarguments.pos.range");
                                return Stream.empty();
                            }
                            if (filter == null) {
                                newAll.add(prevTypes);
                                continue;
                            }
                            // add signatures with all the possible variants
                            for (final SignatureType filterType : filter) {
                                if (!prevTypes.get(p).isSameType(filterType.returnType(), types)) {
                                    context.error("methodhandles.filterarguments.type.mismatch");
                                    return Stream.empty();
                                }
                                final List<ClassType> newTypes = new ArrayList<>(prevTypes);
                                newTypes.set(p, filterType.parameterTypes().getFirst());
                                newAll.add(newTypes);
                            }
                        }
                        all = newAll;
                        p++; // next parameter
                    }
                    for (final List<ClassType> classTypes : all) {
                        result.add(adapter().construct(classTypes, adapter().type(sigLike)));
                    }
                }
            }
            return result.stream();
        }
    }
}
