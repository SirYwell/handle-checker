package org.checkerframework.checker.handles.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.lang.model.util.Types;

import org.checkerframework.checker.handles.context.EvaluationContext;
import org.checkerframework.checker.handles.type.AccessorType;
import org.checkerframework.checker.handles.type.ClassType;
import org.checkerframework.checker.handles.type.SignatureType;

public record FilterValueNode(AccessorNode target, SignatureNode toTarget, SignatureNode fromTarget)
    implements AccessorNode {
    @Override
    public Stream<AccessorType> evaluate(final EvaluationContext context) {
        final SignatureType[] toTarget = toTarget().evaluate(context).toArray(SignatureType[]::new);
        final SignatureType[] fromTarget = fromTarget().evaluate(context).toArray(SignatureType[]::new);
        final AccessorType[] target = target().evaluate(context).toArray(AccessorType[]::new);
        final Types types = context.checker().getTypeUtils();
        Stream.Builder<AccessorType> result = Stream.builder();
        for (final AccessorType t : target) {
            final ClassType variableType = t.variableType();
            for (final SignatureType tt : toTarget) {
                if (tt.parameterTypes().isEmpty() || !variableType.isSameType(tt.returnType(), types)) {
                    context.error("methodhandles.filtervalue.variable.type.mismatch");
                    return Stream.empty();
                }
                for (final SignatureType ft : fromTarget) {
                    if (ft.parameterTypes().size() != tt.parameterTypes().size()) {
                        context.error("methodhandles.filtervalue.parameter.count.mismatch");
                        return Stream.empty();
                    }
                    if (!variableType.isSameType(ft.parameterTypes().getLast(), types)) {
                        context.error("methodhandles.filtervalue.variable.type.mismatch");
                        return Stream.empty();
                    }
                    if (!ft.returnType().isSameType(tt.parameterTypes().getLast(), types)) {
                        context.error("methodhandles.filtervalue.variable.type.mismatch");
                        return Stream.empty();
                    }
                    for (int i = 0; i < ft.parameterTypes().size() - 1; i++) {
                        if (!tt.parameterTypes().get(i).isSameType(ft.parameterTypes().get(i), types)) {
                            context.error("methodhandles.filtervalue.parameter.type.mismatch");
                            return Stream.empty();
                        }
                    }
                    final List<ClassType> classTypes = new ArrayList<>(t.coordinateTypes());
                    classTypes.addAll(tt.parameterTypes().subList(0, tt.parameterTypes().size() - 1));
                    result.add(new AccessorType(classTypes, ft.returnType(), false));
                }
            }
        }
        return result.build();
    }
}
