package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.behavior.result.EvaluationResult;
import org.checkerframework.checker.handles.behavior.result.NormalResult;
import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.type.adapter.Adapter;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record InsertParameterTypesNode(
    BehaviorNode<SignatureType> receiver,
    BehaviorNode<IntType> index,
    List<BehaviorNode<ClassType>> insertedTypes
) implements BehaviorNode<SignatureType> {

    @Override
    public EvaluationResult<SignatureType> evaluate(final EvaluationContext context) {
        return new InsertClassTypesEvaluator<>(
            Adapter.SIGNATURE_TYPE_ADAPTER,
            (nl, o) -> new SignatureType(nl, o.returnType())
        ).evaluate(receiver(), index(), insertedTypes(), context);
    }

    record InsertClassTypesEvaluator<T extends Type>(
        Adapter<T> adapter,
        BiFunction<List<ClassType>, T, T> changer
    ) {

        public EvaluationResult<T> evaluate(
            BehaviorNode<T> targetNode,
            BehaviorNode<IntType> posNode,
            List<BehaviorNode<ClassType>> valueTypesNodes,
            EvaluationContext context
        ) {
            EvaluationResult<T> targetResult = targetNode.evaluate(context);
            EvaluationResult<IntType> posResult = posNode.evaluate(context);
            List<EvaluationResult<ClassType>> valueTypeResults = CollectionSupport.map(
                valueTypesNodes,
                n -> n.evaluate(context)
            );
            if (EvaluationResult.anyIllegal(targetResult, posResult) || EvaluationResult.anyIllegal(valueTypeResults)) {
                return adapter().fail();
            }
            if (EvaluationResult.anyUnknown(targetResult, posResult)) {
                context.error("methodtype.parameter.index.outofbounds");
                return adapter().fail();
            }
            if (EvaluationResult.anyUnknown(valueTypeResults)) {
                context.error("disallowed.void");
                return adapter().fail();
            }
            List<T> target = targetResult.toList();
            List<IntType> pos = posResult.toList();
            List<List<ClassType>> valueTypes = CollectionSupport.map(valueTypeResults, EvaluationResult::toList);
            if (CollectionSupport.any(valueTypes, vt -> anyVoid(vt, context))) {
                context.error("disallowed.void");
                return adapter().fail();
            }
            BiFunction<T, ClassType, T> appender = (sigLike, classType) -> {
                final List<ClassType> classTypes = adapter().typeList(sigLike);
                return adapter().construct(CollectionSupport.append(classTypes, classType), adapter().type(sigLike));
            };
            Stream<T> result = Stream.empty();
            for (T t : target) {
                var insert = insert(t, pos, valueTypes, appender, context);
                if (!(insert instanceof NormalResult<T>(_, var r))) {
                    return insert;
                }
                result = Stream.concat(result, r);
            }
            return adapter.normal(result);
        }

        private EvaluationResult<T> insert(final T sigType, final List<IntType> pos, List<List<ClassType>> toAdd,
                                           final BiFunction<T, ClassType, T> appender, final EvaluationContext context) {
            Stream<T> result = Stream.empty();
            for (IntType p : pos) {
                final List<ClassType> classTypes = adapter().typeList(sigType);
                if (classTypes.size() < p.value() || p.value() < 0) {
                    context.checker().reportError(context.tree(), "methodtype.parameter.index", p.value());
                    return adapter().fail();
                }
                final T leading = changer().apply(classTypes.subList(0, p.value()), sigType);
                List<ClassType> trailing =
                    classTypes.subList(p.value(), classTypes.size());
                result = Stream.concat(result, new AppendParameterTypesNode.AppendClassTypeEvaluator<>(toAdd, appender)
                    .evaluate(List.of(leading))
                    .stream()
                    .map(appended -> {
                        for (final ClassType classType : trailing) {
                            appended = appender.apply(appended, classType);
                        }
                        return appended;
                    }));
            }
            return adapter().normal(result);
        }
    }
}
