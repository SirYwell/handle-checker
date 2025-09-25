package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.type.TypeKind;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

public record CollectArgumentsNode(SignatureNode target, IntNode pos, SignatureNode filter)
    implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final int minParameterCount = target().evaluate(context)
            .mapToInt(s -> s.parameterTypes().size())
            .min().orElseThrow();
        final int maxPos = pos().evaluate(context).mapToInt(IntType::value).max().orElseThrow();
        final boolean anyPosBelowZero = pos().evaluate(context).anyMatch(p -> p.value() < 0);
        boolean anyNonVoid = filter().evaluate(context)
            .anyMatch(signatureType -> signatureType.returnType().type().getKind() != TypeKind.VOID);
        if (anyPosBelowZero || maxPos > minParameterCount || (anyNonVoid && maxPos >= minParameterCount)) {
            context.checker().reportError(context.tree(), "methodhandles.collectarguments.pos");
            return Stream.empty();
        }
        return target().evaluate(context)
            .flatMap(ts -> withTarget(ts, context));
    }

    private Stream<SignatureType> withTarget(final SignatureType targetSignature, final EvaluationContext context) {
        record Split(List<ClassType> leading, List<ClassType> trailing) {
        }
        final List<ClassType> classTypes = targetSignature.parameterTypes();
        return pos().ints().stream()
            .map(pos -> new Split(classTypes.subList(0, pos.value()),
                classTypes.subList(pos.value(), classTypes.size())))
            .flatMap(split -> filter()
                .evaluate(context)
                .map(filter -> {
                    final List<ClassType> newParams = new ArrayList<>(split.leading());
                    newParams.addAll(filter.parameterTypes());
                    if (filter.returnType().type().getKind() == TypeKind.VOID) {
                        newParams.addAll(split.trailing());
                    } else {
                        // TODO check type -> fail on mismatch
                        newParams.addAll(split.trailing().subList(1, split.trailing().size()));
                    }
                    return new SignatureType(newParams, targetSignature.returnType());
                })
            );
    }
}
