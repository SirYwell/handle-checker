package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.lang.model.type.ArrayType;
import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record AsCollectorNode(SignatureNode receiver, @Nullable IntNode pos,
                              ClassNode arrayType,
                              IntNode arrayLength) implements SignatureNode {

    @Override
    public Stream<SignatureType> evaluate(final EvaluationContext context) {
        List<SignatureType> receiver = receiver().evaluate(context).toList();
        List<ClassType> arrayType = arrayType().evaluate(context).toList();
        List<IntType> arrayLength = arrayLength().evaluate(context).toList();
        if (context.failIfAnyUnknown(receiver, arrayType, arrayLength)) {
            return Stream.empty();
        }
        List<IntType> pos = pos() == null ? null : pos().evaluate(context).toList();
        if (pos != null && context.failIfAnyUnknown(pos)) {
            return Stream.empty();
        }
        Stream.Builder<SignatureType> result = Stream.builder();
        for (SignatureType rec : receiver) {
            List<IntType> ps;
            if (pos == null) {
                ps = List.of(new IntType(rec.parameterTypes().size() - 1));
            } else {
                ps = pos;
            }
            for (IntType p : ps) {
                if (p.value() < 0 || p.value() >= rec.parameterTypes().size()) {
                    context.error("methodhandles.ascollector.pos.range");
                    return Stream.empty();
                }
                for (IntType l : arrayLength) {
                    if (l.value() < 0) {
                        context.error("methodhandles.ascollector.length.negative");
                        return Stream.empty();
                    }
                    for (ClassType at : arrayType) {
                        if (at.type().getKind() != TypeKind.ARRAY) {
                            context.error("methodhandles.ascollector.arraytype");
                            return Stream.empty();
                        }
                        ClassType component = new ClassType(((ArrayType) at.type()).getComponentType());
                        List<ClassType> params = new ArrayList<>(rec.parameterTypes());
                        ClassType current = params.remove(p.value());
                        if (!context.processingEnv().getTypeUtils().isAssignable(at.type(), current.type())) {
                            context.error("methodhandles.ascollector.type");
                            return Stream.empty();
                        }
                        params.addAll(p.value(), Collections.nCopies(l.value(), component));
                        result.add(new SignatureType(params, rec.returnType()));
                    }
                }
            }
        }
        return result.build();
    }
}
