package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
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
        return new InsertClassTypesEvaluator<>(SignatureType::parameterTypes,
            (nl, o) -> new SignatureType(nl, o.returnType()))
            .evaluate(receiver(), index(), insertedTypes(), context);
    }

    record InsertClassTypesEvaluator<T extends Type, N extends BehaviorNode<T>>(
        Function<T, List<ClassType>> getClassTypes,
        BiFunction<List<ClassType>, T, T> changer
    ) {

        public Stream<T> evaluate(final N target, final IntNode pos, final List<ClassNode> valueTypes,
                                  final EvaluationContext context) {
            if (anyVoid(valueTypes, context)) {
                context.checker().reportError(context.tree(), "disallowed.void");
                return Stream.empty();
            }
            BiFunction<T, ClassType, T> appender = (sigLike, classType) -> {
                final List<ClassType> classTypes = getClassTypes().apply(sigLike);
                return changer.apply(CollectionSupport.append(classTypes, classType), sigLike);
            };
            return target.evaluate(context)
                .flatMap(sigLike -> insert(sigLike, pos, valueTypes, appender, context));
        }

        private Stream<T> insert(final T sigType, final IntNode pos, List<ClassNode> toAdd,
                                 final BiFunction<T, ClassType, T> appender, final EvaluationContext context) {
            return pos.evaluate(context)
                .flatMap(index -> {
                    final List<ClassType> classTypes = getClassTypes().apply(sigType);
                    if (classTypes.size() < index.value() || index.value() < 0) {
                        context.checker().reportError(context.tree(), "methodtype.parameter.index", index.value());
                        return Stream.empty();
                    }
                    final T leading = changer().apply(classTypes.subList(0, index.value()), sigType);
                    List<ClassType> trailing =
                        classTypes.subList(index.value(), classTypes.size());
                    return new AppendParameterTypesNode.AppendClassTypeEvaluator<>(toAdd, appender)
                        .evaluate(Stream.of(leading))
                        .map(appended -> {
                            for (final ClassType classType : trailing) {
                                appended = appender.apply(appended, classType);
                            }
                            return appended;
                        });
                });
        }

    }
}
