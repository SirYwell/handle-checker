package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

public record DropParameterTypesNode(SignatureNode receiver, IntNode start, IntNode end) implements BehaviorNode<SignatureType> {
    @Override
    public void apply(final EvaluationContext context) {
        final Stream<SignatureType> stream = evaluate(context);
        replaceSignature(context, stream);
    }

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final int minEnd = end().ints().stream().mapToInt(IntType::value).min().orElseThrow();
        final int maxEnd = end().ints().stream().mapToInt(IntType::value).max().orElseThrow();
        final int minStart = start().ints().stream().mapToInt(IntType::value).min().orElseThrow();
        final int maxStart = start().ints().stream().mapToInt(IntType::value).max().orElseThrow();
        final int minLength = receiver().signatures().stream()
            .mapToInt(s -> s.parameterTypes().size())
            .min()
            .orElseThrow();
        if (minStart < 0 || minEnd < maxStart || maxEnd > minLength) {
            context.checker().reportError(context.tree(), "methodtype.parameter.range");
            return Stream.empty();
        }
        record Range(int start, int end) {}
        return start().ints().stream().flatMap(s -> end().ints().stream().map(e -> new Range(s.value(), e.value())))
            .flatMap(r -> dropInRange(r.start(), r.end()));
    }

    private Stream<SignatureType> dropInRange(final int start, final int end) {
        return receiver().signatures().stream().map(s -> {
            final ArrayList<ClassType> newParams = new ArrayList<>(s.parameterTypes());
            newParams.subList(start, end).clear();
            return new SignatureType(newParams, s.returnType());
        });
    }
}
