package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.CollectionSupport;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.checkerframework.checker.handles.behavior.NodeSupport.anyVoid;

public record InsertParameterTypesNode(SignatureNode receiver, IntNode index, List<ClassNode> insertedTypes)
    implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        List<IntType> index = index().evaluate(context).toList();
        List<List<ClassType>> insertedTypes = insertedTypes().stream().map(ClassNode::types).toList();
        if (context.failIfAnyUnknown(receiver, index) || context.failIfAnyUnknown(insertedTypes.toArray(List[]::new))) {
            return Stream.empty();
        }
        return new InsertClassTypesEvaluator<>(SignatureType::parameterTypes,
            (nl, o) -> new SignatureType(nl, o.returnType()))
            .evaluate(receiver, index, insertedTypes, context);
    }

    record InsertClassTypesEvaluator<T extends Type, N extends BehaviorNode<T>>(
        Function<T, List<ClassType>> getClassTypes,
        BiFunction<List<ClassType>, T, T> changer
    ) {

        public Stream<T> evaluate(final List<T> target, final List<IntType> pos, final List<List<ClassType>> valueTypes,
                                  final EvaluationContext context) {
            if (CollectionSupport.any(valueTypes, vt -> anyVoid(vt, context))) {
                context.checker().reportError(context.tree(), "disallowed.void");
                return Stream.empty();
            }
            BiFunction<T, ClassType, T> appender = (sigLike, classType) -> {
                final List<ClassType> classTypes = getClassTypes().apply(sigLike);
                return changer.apply(CollectionSupport.append(classTypes, classType), sigLike);
            };
            Stream<T> result = Stream.empty();
            for (T t : target) {
                result = Stream.concat(result, insert(t, pos, valueTypes, appender, context));
            }
            return result;
        }

        private Stream<T> insert(final T sigType, final List<IntType> pos, List<List<ClassType>> toAdd,
                                 final BiFunction<T, ClassType, T> appender, final EvaluationContext context) {
            Stream<T> result = Stream.empty();
            for (IntType p : pos) {
                final List<ClassType> classTypes = getClassTypes().apply(sigType);
                if (classTypes.size() < p.value() || p.value() < 0) {
                    context.checker().reportError(context.tree(), "methodtype.parameter.index", p.value());
                    return Stream.empty();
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
            return result;
        }
    }
}
