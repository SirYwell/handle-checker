package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.handles.type.Type;
import org.checkerframework.checker.handles.util.CollectionSupport;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

public record CollectCoordinatesNode(AccessorNode target, IntNode pos, SignatureNode filter) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        return collect(
            AccessorType::coordinateTypes,
            (ts, l) -> new AccessorType(l, ts.variableType(), false),
            target(),
            pos(),
            filter(),
            context
        );
    }

    static <T extends Type, N extends BehaviorNode<T>> Stream<T> collect(
        final Function<T, List<ClassType>> getClassTypes,
        final BiFunction<T, List<ClassType>, T> ctor, final N target, final IntNode pos,
        final SignatureNode filter, final EvaluationContext context
    ) {
        final OptionalInt minParameterCount =
            target.evaluate(context).mapToInt(s -> getClassTypes.apply(s).size()).min();
        final OptionalInt maxPos = pos.evaluate(context).mapToInt(IntType::value).max();
        List<SignatureType> f = filter.evaluate(context).toList();
        if (f.isEmpty() || minParameterCount.isEmpty() || maxPos.isEmpty()) {
            context.error("unknown.input");
            return Stream.empty();
        }
        final boolean anyPosBelowZero = pos.evaluate(context).anyMatch(p -> p.value() < 0);
        boolean anyNonVoid = CollectionSupport.any(
            f,
            signatureType -> signatureType.returnType().type().getKind() != TypeKind.VOID
        );
        if (anyPosBelowZero
            || maxPos.orElseThrow() > minParameterCount.orElseThrow()
            || (anyNonVoid && maxPos.orElseThrow() >= minParameterCount.orElseThrow())) {
            context.checker().reportError(context.tree(), "methodhandles.collectarguments.pos");
            return Stream.empty();
        }
        return target.evaluate(context)
            .flatMap(ts -> withTarget(getClassTypes.apply(ts), context, pos, filter, l -> ctor.apply(ts, l)));
    }

    private static <T> Stream<T> withTarget(final List<ClassType> classTypes, final EvaluationContext context,
                                            final IntNode posNode, final SignatureNode filterNode,
                                            final Function<List<ClassType>, T> ctor) {
        record Split(List<ClassType> leading, List<ClassType> trailing) {
        }
        return posNode.ints().stream().map(
                pos -> new Split(classTypes.subList(0, pos.value()), classTypes.subList(pos.value(), classTypes.size())))
            .flatMap(split -> filterNode.evaluate(context).map(filter -> {
                final List<ClassType> newParams = new ArrayList<>(split.leading());
                newParams.addAll(filter.parameterTypes());
                if (filter.returnType().type().getKind() == TypeKind.VOID) {
                    newParams.addAll(split.trailing());
                } else {
                    // TODO check type -> fail on mismatch
                    newParams.addAll(split.trailing().subList(1, split.trailing().size()));
                }
                return ctor.apply(newParams);
            }));
    }
}
