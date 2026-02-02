package org.checkerframework.checker.handles.behavior;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.IntType;
import org.checkerframework.checker.handles.type.SignatureType;

import javax.lang.model.type.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record CollectCoordinatesNode(AccessorNode target, IntNode pos, SignatureNode filter) implements AccessorNode {

    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        List<AccessorType> target = target().evaluate(context).toList();
        List<IntType> pos = pos().evaluate(context).toList();
        List<SignatureType> filter = filter().evaluate(context).toList();
        if (context.failIfAnyUnknown(target, pos, filter)) {
            return Stream.empty();
        }
        Stream.Builder<AccessorType> result = Stream.builder();
        for (AccessorType t : target) {
            for (SignatureType f : filter) {
                boolean isVoid = f.returnType().type().getKind() == TypeKind.VOID;
                for (IntType p : pos) {
                    int adjust = isVoid ? 0 : 1;
                    if (p.value() < 0 || p.value() > t.coordinateTypes().size() - adjust) {
                        context.error("methodhandles.collectcoordinates.pos");
                        return Stream.of();
                    }
                    List<ClassType> coordinates = new ArrayList<>(t.coordinateTypes());
                    if (!isVoid) {
                        ClassType remove = coordinates.remove(p.value());
                        if (!remove.isSameType(f.returnType(), context.typeFactory().types)) {
                            context.error("methodhandles.collectcoordinates.type.mismatch");
                            return Stream.empty();
                        }
                    }
                    coordinates.addAll(p.value(), f.parameterTypes());
                    result.add(new AccessorType(coordinates, t.variableType(), false));
                }
            }
        }
        return result.build();
    }
}
