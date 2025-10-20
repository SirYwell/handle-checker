package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.OptionalInt;
import java.util.stream.Stream;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

public record DropParameterTypesNode(SignatureNode receiver, IntNode start, IntNode end) implements SignatureNode {

    private static final int INVALID = -1;

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        final OptionalInt minEnd = end().ints().stream().mapToInt(IntType::value).min();
        final OptionalInt maxEnd = end().ints().stream().mapToInt(IntType::value).max();
        final OptionalInt minStart = start().ints().stream().mapToInt(IntType::value).min();
        final OptionalInt maxStart = start().ints().stream().mapToInt(IntType::value).max();
        final OptionalInt minLength = receiver().evaluate(context)
            .mapToInt(s -> s.parameterTypes().size())
            .min();
        if (Stream.of(minEnd, maxEnd, minStart, maxStart, minLength).anyMatch(OptionalInt::isEmpty)) {
            context.error("methodhandles.unknown.argument");
            return Stream.empty();
        }
        if (minStart.orElseThrow() < 0
            || minEnd.orElseThrow() < maxStart.orElseThrow()
            || maxEnd.orElseThrow() > minLength.orElseThrow()) {
            context.error("methodtype.parameter.range");
            return Stream.empty();
        }
        record Range(int start, int end) {
        }
        return start().ints().stream().flatMap(s -> end().ints().stream().map(e -> new Range(s.value(), e.value())))
            .flatMap(r -> dropInRange(r.start(), r.end(), context));
    }

    private Stream<SignatureType> dropInRange(final int start, final int end, final EvaluationContext context) {
        return receiver().evaluate(context).map(s -> {
            final ArrayList<ClassType> newParams = new ArrayList<>(s.parameterTypes());
            newParams.subList(start, end).clear();
            return new SignatureType(newParams, s.returnType());
        });
    }
}
