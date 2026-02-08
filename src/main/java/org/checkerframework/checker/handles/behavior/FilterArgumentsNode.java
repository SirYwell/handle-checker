package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Types;
import java.util.ArrayList;
import java.util.List;

public record FilterArgumentsNode(
    BehaviorNode<SignatureType> target,
    BehaviorNode<IntType> pos,
    List<BehaviorNode<SignatureType>> filters
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        return new FilterClassTypeEvaluator<>(target(), pos(), filters(), Adapter.SIGNATURE_TYPE_ADAPTER)
            .evaluate(context);
    }

    record FilterClassTypeEvaluator<T extends Type>(
        BehaviorNode<T> target,
        BehaviorNode<IntType> pos,
        List<BehaviorNode<SignatureType>> filters,
        Adapter<T> adapter
    ) {

        EvaluationResult<T> evaluate(final EvaluationContext context) {
            EvaluationResult<T> targetResult = target().evaluate(context);
            EvaluationResult<IntType> posResult = pos().evaluate(context);
            List<EvaluationResult<SignatureType>> filtersResults = CollectionSupport.map(
                filters(),
                n -> n.evaluate(context)
            );
            if (EvaluationResult.anyIllegal(targetResult, posResult) || EvaluationResult.anyIllegal(filtersResults)) {
                return adapter().fail();
            }
            if (EvaluationResult.anyUnknown(targetResult, posResult) || EvaluationResult.anyUnknown(filtersResults)) {
                context.error("methodhandles.filterarguments.type.mismatch");
                return adapter().fail();
            }
            List<List<SignatureType>> filterTypes = new ArrayList<>();
            for (BehaviorNode<SignatureType> filter : filters()) {
                var signature = filter.evaluate(context).toList();
                List<SignatureType> types = new ArrayList<>();
                for (SignatureType signatureType : signature) {
                    if (signatureType.parameterTypes().size() != 1) {
                        context.error("methodhandles.filter.parameter.count");
                        return adapter().fail();
                    }
                    if (signatureType.returnType().type().getKind() == TypeKind.VOID) {
                        context.error("methodhandles.filter.return.void");
                        return adapter().fail();
                    }
                    types.add(signatureType);
                }
                filterTypes.add(types);
            }
            final T[] array = targetResult.toList().toArray(adapter()::array);
            final int[] pos = posResult.toList().stream().mapToInt(IntType::value).toArray();
            if (pos.length == 0 || array.length == 0) {
                context.error("unknown.input");
                return adapter().fail();
            }
            List<T> result = new ArrayList<>();
            final Types types = context.processingEnv().getTypeUtils();
            for (final T sigLike : array) {
                for (int p : pos) {
                    final List<ClassType> parameterTypes = adapter().typeList(sigLike);
                    if (p < 0 || p > parameterTypes.size()) { // p >= is valid for empty filter list
                        context.error("methodhandles.filterarguments.pos.range");
                        return adapter().fail();
                    }
                    List<List<ClassType>> all = new ArrayList<>();
                    all.add(new ArrayList<>(parameterTypes));
                    for (final List<SignatureType> filter : filterTypes) {
                        List<List<ClassType>> newAll = new ArrayList<>();
                        for (final List<ClassType> prevTypes : all) {
                            if (prevTypes.size() <= p) {
                                context.error("methodhandles.filterarguments.pos.range");
                                return adapter().fail();
                            }
                            if (filter == null) {
                                newAll.add(prevTypes);
                                continue;
                            }
                            // add values with all the possible variants
                            for (final SignatureType filterType : filter) {
                                if (!prevTypes.get(p).isSameType(filterType.returnType(), types)) {
                                    context.error("methodhandles.filterarguments.type.mismatch");
                                    return adapter().fail();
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
            return adapter().normal(result.stream());
        }
    }
}
